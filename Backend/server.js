const express = require('express');
const cors = require('cors');
require('dotenv').config();

const pool = require('./config/database');
const authRoutes = require('./routes/authRoutes');
const ingredientRoutes = require("./routes/ingredientRoutes");
const shoppingRoutes = require("./routes/shoppingRoutes");
const favoriteRoutes = require("./routes/favoriteRoutes");

const app = express();

// Middleware
app.use(cors());
app.use(express.json());

// Route utama
app.get('/', (req, res) => {
    res.json({
        message: 'Backend SisaBisa berhasil berjalan!'
    });
});

// Tes koneksi database
app.get('/db-test', async (req, res) => {
    try {
        const result = await pool.query('SELECT NOW()');

        res.json({
            message: 'Koneksi PostgreSQL berhasil!',
            time: result.rows[0].now
        });
    } catch (error) {
        console.error(error);

        res.status(500).json({
            message: 'Koneksi database gagal'
        });
    }
});

// Route autentikasi
app.use('/api/auth', authRoutes);
// Route ingredients
app.use("/api/ingredients", ingredientRoutes);
// Route shopping list
app.use("/api/shopping", shoppingRoutes);
// Route favorite recipes
app.use("/api/favorites", favoriteRoutes);

// Menjalankan server
const PORT = process.env.PORT || 3000;

app.listen(PORT, () => {
    console.log(`Server SisaBisa berjalan di port ${PORT}`);
});
