
const express = require("express");
const router = express.Router();

const {
  getFavorites,
  createFavorite,
  updateFavorite,
  deleteFavorite,
} = require("../controllers/favoriteController");

const authenticateToken = require("../middleware/authMiddleware");

// Menampilkan dan mencari resep favorit
router.get("/", authenticateToken, getFavorites);

// Menambahkan resep ke favorit
router.post("/", authenticateToken, createFavorite);

// Mengubah catatan pribadi resep
router.put("/:id", authenticateToken, updateFavorite);

// Menghapus resep favorit
router.delete("/:id", authenticateToken, deleteFavorite);

module.exports = router;
