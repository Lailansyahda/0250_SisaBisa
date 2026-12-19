const express = require("express");
const router = express.Router();

const {
  getIngredients,
  createIngredient,
  updateIngredient,
  deleteIngredient,
} = require("../controllers/ingredientController");

// Import middleware autentikasi
const authenticateToken = require("../middleware/authMiddleware");

// Semua endpoint ingredients wajib menggunakan Access Token
router.get("/", authenticateToken, getIngredients);
router.post("/", authenticateToken, createIngredient);
router.put("/:id", authenticateToken, updateIngredient);
router.delete("/:id", authenticateToken, deleteIngredient);

module.exports = router;
