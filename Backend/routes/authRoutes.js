const express = require('express');
const router = express.Router();

const {
    register,
    login,
    refreshAccessToken
} = require('../controllers/authController');

const authenticateToken = require('../middleware/authMiddleware');

// Register
router.post('/register', register);

// Login
router.post('/login', login);

// Cek pengguna yang sedang login
router.get('/me', authenticateToken, (req, res) => {
    res.status(200).json({
        message: 'Token valid. Pengguna berhasil dikenali.',
        user: req.user
    });
});

// Refresh Access Token
router.post('/refresh', refreshAccessToken);

module.exports = router;
