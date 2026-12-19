const express = require("express");
const router = express.Router();

const {
  getShoppingItems,
  createShoppingItem,
  updateShoppingItem,
  deleteShoppingItem,
} = require("../controllers/shoppingController");

const authenticateToken = require("../middleware/authMiddleware");

// Menampilkan daftar belanja
router.get("/", authenticateToken, getShoppingItems);

// Menambahkan item belanja manual
router.post("/", authenticateToken, createShoppingItem);

// Mengubah item belanja
router.put("/:id", authenticateToken, updateShoppingItem);
    
// Menghapus item belanja / menandai yang sudah dibeli
router.delete("/:id", authenticateToken, deleteShoppingItem);

module.exports = router;