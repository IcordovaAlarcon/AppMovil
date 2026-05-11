// ============================================================
// BACKEND Node.js + Express → Oracle 21c
// ============================================================
// Instalar dependencias:
//   npm install express oracledb jsonwebtoken bcryptjs dotenv cors
// ============================================================

require('dotenv').config();
const express = require('express');
const oracledb = require('oracledb');
const jwt = require('jsonwebtoken');
const bcrypt = require('bcryptjs');
const cors = require('cors');

const app = express();
app.use(express.json());
app.use(cors());

// --- Configuración Oracle ---
const requiredEnv = ['DB_USER', 'DB_PASSWORD', 'DB_HOST', 'JWT_SECRET'];
const missingEnv = requiredEnv.filter(key => !process.env[key]);
if (missingEnv.length > 0) {
    console.error(`Error: variables de entorno faltantes: ${missingEnv.join(', ')}`);
    process.exit(1);
}

const DB_CONFIG = {
    user: process.env.DB_USER,
    password: process.env.DB_PASSWORD,
    connectString: process.env.DB_HOST,
};

const JWT_SECRET = process.env.JWT_SECRET;

// --- Middleware: verificar JWT ---
function authMiddleware(req, res, next) {
    const header = req.headers['authorization'];
    if (!header) return res.status(401).json({ error: 'Token requerido' });

    const token = header.split(' ')[1];
    try {
        req.user = jwt.verify(token, JWT_SECRET);
        next();
    } catch {
        return res.status(401).json({ error: 'Token inválido' });
    }
}

// --- Helper: obtener conexión Oracle ---
async function getConn() {
    return await oracledb.getConnection(DB_CONFIG);
}

// ============================================================
// RUTAS AUTH
// ============================================================

// POST /auth/login
app.post('/auth/login', async (req, res) => {
    const { username, password } = req.body;
    let conn;

    try {
        conn = await getConn();

        const result = await conn.execute(
            `SELECT ID, NOMBRE, PASSWORD_HASH, ROL 
             FROM MDA_APP_USUARIOS 
             WHERE USERNAME = :username AND ACTIVO = 1`,
            { username },
            { outFormat: oracledb.OUT_FORMAT_OBJECT }
        );

        if (result.rows.length === 0) {
            return res.status(401).json({ error: 'Credenciales inválidas' });
        }

        const user = result.rows[0];
        const passwordValido = await bcrypt.compare(password, user.PASSWORD_HASH);

        if (!passwordValido) {
            return res.status(401).json({ error: 'Credenciales inválidas' });
        }

        const token = jwt.sign(
            { id: user.ID, username, rol: user.ROL },
            JWT_SECRET,
            { expiresIn: '8h' }
        );

        res.json({ token, nombre: user.NOMBRE, rol: user.ROL });

    } catch (err) {
        console.error(err);
        res.status(500).json({ error: 'Error del servidor' });
    } finally {
        if (conn) await conn.close();
    }
});

app.post('/auth/registro', async (req, res) => {
    const { username, password, nombre } = req.body;
 
    if (!username || !password || !nombre) {
        return res.status(400).json({ error: 'Todos los campos son requeridos' });
    }
 
    if (password.length < 6) {
        return res.status(400).json({ error: 'La contraseña debe tener al menos 6 caracteres' });
    }
 
    let conn;
    try {
        conn = await getConn();
 
        // Verificar si el usuario ya existe
        const existe = await conn.execute(
            `SELECT COUNT(*) AS TOTAL FROM MDA_APP_USUARIOS WHERE USERNAME = :username`,
            { username: username.trim() },
            { outFormat: oracledb.OUT_FORMAT_OBJECT }
        );
 
        if (existe.rows[0].TOTAL > 0) {
            return res.status(409).json({ error: 'El nombre de usuario ya está en uso' });
        }
 
        // Hashear la contraseña con bcrypt
        const passwordHash = await bcrypt.hash(password, 10);
 
        // Insertar el nuevo usuario
        await conn.execute(
            `INSERT INTO MDA_APP_USUARIOS (USERNAME, PASSWORD_HASH, NOMBRE, ROL, ACTIVO)
             VALUES (:username, :passwordHash, :nombre, 'USER', 1)`,
            {
                username: username.trim(),
                passwordHash,
                nombre: nombre.trim()
            }
        );
 
        await conn.commit();
 
        res.status(201).json({ message: 'Usuario registrado exitosamente' });
 
    } catch (err) {
        console.error('Error en registro:', err);
        res.status(500).json({ error: 'Error al registrar usuario' });
    } finally {
        if (conn) await conn.close();
    }
});


// ============================================================
// RUTAS USUARIOS (protegidas con JWT)
// ============================================================

// GET /usuarios
app.get('/usuarios', authMiddleware, async (req, res) => {
    let conn;
    try {
        conn = await getConn();
        const result = await conn.execute(
            `SELECT USUARIO_ID, USERNAME, NOMBRE, ROL, CLIENTE_ID, ACTIVO, FECHA_CREACION, ULTIMO_LOGIN
             FROM MDA_USUARIOS
             ORDER BY NOMBRE`,
            {},
            { outFormat: oracledb.OUT_FORMAT_OBJECT }
        );

        const usuarios = result.rows.map(row => ({
            id: row.USUARIO_ID,
            username: row.USERNAME,
            nombre: row.NOMBRE,
            rol: row.ROL,
            clienteId: row.CLIENTE_ID,
            activo: row.ACTIVO === 1,
            fechaCreacion: row.FECHA_CREACION,
            ultimoLogin: row.ULTIMO_LOGIN
        }));

        res.json(usuarios);
    } catch (err) {
        console.error(err);
        res.status(500).json({ error: 'Error al consultar Oracle' });
    } finally {
        if (conn) await conn.close();
    }
});

// GET /usuarios/:id
app.get('/usuarios/:id', authMiddleware, async (req, res) => {
    let conn;
    try {
        conn = await getConn();
        const result = await conn.execute(
            `SELECT USUARIO_ID, USERNAME, NOMBRE, ROL, CLIENTE_ID, ACTIVO, FECHA_CREACION, ULTIMO_LOGIN
             FROM MDA_USUARIOS WHERE USUARIO_ID = :id`,
            { id: parseInt(req.params.id) },
            { outFormat: oracledb.OUT_FORMAT_OBJECT }
        );

        if (result.rows.length === 0) {
            return res.status(404).json({ error: 'Usuario no encontrado' });
        }

        const row = result.rows[0];
        res.json({
            id: row.USUARIO_ID,
            username: row.USERNAME,
            nombre: row.NOMBRE,
            rol: row.ROL,
            clienteId: row.CLIENTE_ID,
            activo: row.ACTIVO === 1,
            fechaCreacion: row.FECHA_CREACION,
            ultimoLogin: row.ULTIMO_LOGIN
        });
    } catch (err) {
        res.status(500).json({ error: 'Error al consultar Oracle' });
    } finally {
        if (conn) await conn.close();
    }
});

// POST /usuarios
app.post('/usuarios', authMiddleware, async (req, res) => {
    const { username, nombre, rol } = req.body;
    let conn;
    try {
        conn = await getConn();
        const result = await conn.execute(
            `INSERT INTO MDA_USUARIOS (USERNAME, NOMBRE, ROL, ACTIVO)
             VALUES (:username, :nombre, :rol, 1)
             RETURNING USUARIO_ID INTO :id`,
            {
                username, nombre, rol: rol || 'USER',
                id: { dir: oracledb.BIND_OUT, type: oracledb.NUMBER }
            }
        );
        await conn.commit();
        res.status(201).json({ id: result.outBinds.id[0], username, nombre, rol: rol || 'USER', activo: true });
    } catch (err) {
        res.status(500).json({ error: 'Error al insertar en Oracle' });
    } finally {
        if (conn) await conn.close();
    }
});

// PUT /usuarios/:id
app.put('/usuarios/:id', authMiddleware, async (req, res) => {
    const { username, nombre, rol, activo } = req.body;
    let conn;
    try {
        conn = await getConn();
        await conn.execute(
            `UPDATE MDA_USUARIOS SET USERNAME=:username, NOMBRE=:nombre, ROL=:rol, ACTIVO=:activo
             WHERE USUARIO_ID=:id`,
            { username, nombre, rol, activo: activo ? 1 : 0, id: parseInt(req.params.id) }
        );
        await conn.commit();
        res.json({ success: true });
    } catch (err) {
        res.status(500).json({ error: 'Error al actualizar en Oracle' });
    } finally {
        if (conn) await conn.close();
    }
});

// DELETE /usuarios/:id
app.delete('/usuarios/:id', authMiddleware, async (req, res) => {
    let conn;
    try {
        conn = await getConn();
        await conn.execute(
            `DELETE FROM MDA_USUARIOS WHERE USUARIO_ID = :id`,
            { id: parseInt(req.params.id) }
        );
        await conn.commit();
        res.status(204).send();
    } catch (err) {
        res.status(500).json({ error: 'Error al eliminar en Oracle' });
    } finally {
        if (conn) await conn.close();
    }
});

// ============================================================
// RUTAS PRODUCTOS (protegidas con JWT)
// ============================================================

// GET /productos
app.get('/productos', authMiddleware, async (req, res) => {
    let conn;
    try {
        conn = await getConn();
        const result = await conn.execute(
            `SELECT
                p.PRODUCTO_ID,
                p.REFERENCIA,
                p.NOMBRE,
                p.DESCRIPCION,
                t.NOMBRE AS TIPO_MUEBLE,
                p.MATERIAL,
                p.DIM_ALTO_CM,
                p.DIM_ANCHO_CM,
                p.DIM_PROF_CM,
                p.COLOR,
                p.PESO_GRAMOS,
                p.FOTO_URL,
                p.PRECIO,
                p.ACTIVO
             FROM MDA_PRODUCTOS p
             LEFT JOIN MDA_TIPOS_MUEBLE t ON p.TIPO_MUEBLE_ID = t.TIPO_MUEBLE_ID
             WHERE p.ACTIVO = 'S'
             ORDER BY p.PRODUCTO_ID`,
            {},
            { outFormat: oracledb.OUT_FORMAT_OBJECT }
        );

        const productos = result.rows.map(row => ({
            productoId: row.PRODUCTO_ID,
            referencia: row.REFERENCIA,
            nombre: row.NOMBRE,
            descripcion: row.DESCRIPCION,
            tipoMueble: row.TIPO_MUEBLE,
            material: row.MATERIAL,
            dimAltoCm: row.DIM_ALTO_CM,
            dimAnchoCm: row.DIM_ANCHO_CM,
            dimProfCm: row.DIM_PROF_CM,
            color: row.COLOR,
            pesoGramos: row.PESO_GRAMOS,
            fotoUrl: row.FOTO_URL,
            precio: row.PRECIO,
            activo: row.ACTIVO
        }));

        res.json(productos);
    } catch (err) {
        console.error('Error al obtener productos:', err);
        res.status(500).json({ error: 'Error al consultar productos' });
    } finally {
        if (conn) await conn.close();
    }
});

// GET /productos/:id
app.get('/productos/:id', authMiddleware, async (req, res) => {
    let conn;
    try {
        conn = await getConn();
        const result = await conn.execute(
            `SELECT
                p.PRODUCTO_ID,
                p.REFERENCIA,
                p.NOMBRE,
                p.DESCRIPCION,
                t.NOMBRE AS TIPO_MUEBLE,
                p.MATERIAL,
                p.DIM_ALTO_CM,
                p.DIM_ANCHO_CM,
                p.DIM_PROF_CM,
                p.COLOR,
                p.PESO_GRAMOS,
                p.FOTO_URL,
                p.PRECIO,
                p.ACTIVO
             FROM MDA_PRODUCTOS p
             LEFT JOIN MDA_TIPOS_MUEBLE t ON p.TIPO_MUEBLE_ID = t.TIPO_MUEBLE_ID
             WHERE p.PRODUCTO_ID = :id`,
            { id: parseInt(req.params.id) },
            { outFormat: oracledb.OUT_FORMAT_OBJECT }
        );

        if (result.rows.length === 0) {
            return res.status(404).json({ error: 'Producto no encontrado' });
        }

        const row = result.rows[0];
        res.json({
            productoId: row.PRODUCTO_ID,
            referencia: row.REFERENCIA,
            nombre: row.NOMBRE,
            descripcion: row.DESCRIPCION,
            tipoMueble: row.TIPO_MUEBLE,
            material: row.MATERIAL,
            dimAltoCm: row.DIM_ALTO_CM,
            dimAnchoCm: row.DIM_ANCHO_CM,
            dimProfCm: row.DIM_PROF_CM,
            color: row.COLOR,
            pesoGramos: row.PESO_GRAMOS,
            fotoUrl: row.FOTO_URL,
            precio: row.PRECIO,
            activo: row.ACTIVO
        });
    } catch (err) {
        console.error('Error al obtener producto:', err);
        res.status(500).json({ error: 'Error al consultar producto' });
    } finally {
        if (conn) await conn.close();
    }
});

// --- Iniciar servidor ---
const PORT = process.env.PORT || 3000;
app.listen(PORT, () => console.log(`Backend corriendo en puerto ${PORT}`));