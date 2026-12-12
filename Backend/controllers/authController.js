const pool = require('../config/database');
const bcrypt = require('bcrypt');
const jwt = require('jsonwebtoken');

// Register pengguna
const register = async (req, res) => {
    try {
        const { name, email, password } = req.body;

        // Validasi input
        if (!name || !email || !password) {
            return res.status(400).json({
                message: 'Nama, email, dan password wajib diisi.'
            });
        }

        if (password.length < 6) {
            return res.status(400).json({
                message: 'Password minimal 6 karakter.'
            });
        }

        // Cek apakah email sudah digunakan
        const existingUser = await pool.query(
            'SELECT id FROM users WHERE email = $1',
            [email]
        );

        if (existingUser.rows.length > 0) {
            return res.status(400).json({
                message: 'Email sudah terdaftar.'
            });
        }

        // Mengamankan password
        const passwordHash = await bcrypt.hash(password, 10);

        // Simpan pengguna ke database
        const result = await pool.query(
            `INSERT INTO users (name, email, password_hash)
             VALUES ($1, $2, $3)
             RETURNING id, name, email, created_at`,
            [name, email, passwordHash]
        );

        const user = result.rows[0];

        // Membuat Access Token
        const accessToken = jwt.sign(
            { id: user.id, email: user.email, type: 'access' },
            process.env.JWT_ACCESS_SECRET,
            { expiresIn: process.env.JWT_ACCESS_EXPIRES_IN }
        );

        // Membuat Refresh Token
        const refreshToken = jwt.sign(
            { id: user.id, type: 'refresh' },
            process.env.JWT_REFRESH_SECRET,
            { expiresIn: process.env.JWT_REFRESH_EXPIRES_IN }
        );

        return res.status(201).json({
            message: 'Registrasi berhasil.',
            user,
            accessToken,
            refreshToken
        });

    } catch (error) {
        console.error('Register error:', error);

        return res.status(500).json({
            message: 'Terjadi kesalahan pada server.'
        });
    }
};


// Login pengguna
const login = async (req, res) => {
    try {
        const { email, password } = req.body;

        // Validasi input
        if (!email || !password) {
            return res.status(400).json({
                message: 'Email dan password wajib diisi.'
            });
        }

        // Cari pengguna berdasarkan email
        const result = await pool.query(
            'SELECT * FROM users WHERE email = $1',
            [email]
        );

        if (result.rows.length === 0) {
            return res.status(401).json({
                message: 'Email atau password salah.'
            });
        }

        const user = result.rows[0];

        // Periksa password
        const isMatch = await bcrypt.compare(
            password,
            user.password_hash
        );

        if (!isMatch) {
            return res.status(401).json({
                message: 'Email atau password salah.'
            });
        }

        // Buat Access Token
        const accessToken = jwt.sign(
            { id: user.id, email: user.email, type: 'access' },
            process.env.JWT_ACCESS_SECRET,
            { expiresIn: process.env.JWT_ACCESS_EXPIRES_IN }
        );

        // Buat Refresh Token
        const refreshToken = jwt.sign(
            { id: user.id, type: 'refresh' },
            process.env.JWT_REFRESH_SECRET,
            { expiresIn: process.env.JWT_REFRESH_EXPIRES_IN }
        );

        // Kirim respons
        return res.status(200).json({
            message: 'Login berhasil.',
            user: {
                id: user.id,
                name: user.name,
                email: user.email
            },
            accessToken,
            refreshToken
        });

    } catch (error) {
        console.error('Login error:', error);

        return res.status(500).json({
            message: 'Terjadi kesalahan pada server.'
        });
    }
};


// Refresh Access Token
const refreshAccessToken = async (req, res) => {
    try {
        const { refreshToken } = req.body;

        if (!refreshToken) {
            return res.status(400).json({
                message: 'Refresh token wajib diisi.'
            });
        }

        // Verifikasi Refresh Token
        const decoded = jwt.verify(
            refreshToken,
            process.env.JWT_REFRESH_SECRET
        );

        // Pastikan token merupakan Refresh Token
        if (decoded.type !== 'refresh') {
            return res.status(401).json({
                message: 'Token bukan Refresh Token.'
            });
        }

        // Pastikan pengguna masih terdaftar
        const result = await pool.query(
            'SELECT id, name, email FROM users WHERE id = $1',
            [decoded.id]
        );

        if (result.rows.length === 0) {
            return res.status(401).json({
                message: 'Pengguna tidak ditemukan.'
            });
        }

        const user = result.rows[0];

        // Buat Access Token baru
        const accessToken = jwt.sign(
            {
                id: user.id,
                email: user.email,
                type: 'access'
            },
            process.env.JWT_ACCESS_SECRET,
            {
                expiresIn: process.env.JWT_ACCESS_EXPIRES_IN
            }
        );

        return res.status(200).json({
            message: 'Access Token berhasil diperbarui.',
            accessToken
        });

    } catch (error) {
        return res.status(401).json({
            message: 'Refresh Token tidak valid atau sudah kedaluwarsa.'
        });
    }
};

module.exports = { register, login, refreshAccessToken };