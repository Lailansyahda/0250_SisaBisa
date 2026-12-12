
const jwt = require('jsonwebtoken');

// Memeriksa Access Token pengguna
const authenticateToken = (req, res, next) => {
    try {
        // Ambil token dari header Authorization
        const authHeader = req.headers.authorization;

        if (!authHeader || !authHeader.startsWith('Bearer ')) {
            return res.status(401).json({
                message: 'Access token tidak ditemukan.'
            });
        }

        const token = authHeader.split(' ')[1];

        // Verifikasi token
        const decoded = jwt.verify(
            token,
            process.env.JWT_ACCESS_SECRET
        );

        // Pastikan token merupakan Access Token
        if (decoded.type !== 'access') {
            return res.status(401).json({
                message: 'Token tidak valid untuk akses ini.'
            });
        }

        // Simpan data pengguna agar bisa digunakan controller
        req.user = decoded;

        next();

    } catch (error) {
        return res.status(401).json({
            message: 'Access token tidak valid atau sudah kedaluwarsa.'
        });
    }
};

module.exports = authenticateToken;
