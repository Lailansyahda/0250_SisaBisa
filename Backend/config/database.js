const { Pool } = require('pg');
require('dotenv').config();

const pool = new Pool({
    connectionString: process.env.DATABASE_URL,
    ssl: {
        rejectUnauthorized: false
    }
});

pool.connect()
    .then((client) => {
        console.log('Berhasil terhubung ke database cloud!');
        client.release();
    })
    .catch((err) => {
        console.error('Koneksi database gagal:', err.message);
    });

module.exports = pool;
