
const pool = require("../config/database");

// GET: Menampilkan daftar resep favorit
const getFavorites = async (req, res) => {
  try {
    const { search } = req.query;

    let query = `
      SELECT *
      FROM favorite_recipes
      WHERE user_id = $1
    `;

    const values = [req.user.id];

    // Pencarian berdasarkan nama resep
    if (search) {
      query += ` AND recipe_name ILIKE $2`;
      values.push(`%${search}%`);
    }

    query += ` ORDER BY saved_at DESC`;

    const result = await pool.query(query, values);

    res.status(200).json({
      message: "Berhasil mengambil resep favorit",
      data: result.rows,
    });
  } catch (error) {
    res.status(500).json({
      message: "Gagal mengambil resep favorit",
      error: error.message,
    });
  }
};

// POST: Menambahkan resep dari TheMealDB ke favorit
const createFavorite = async (req, res) => {
  try {
    const {
      external_recipe_id,
      recipe_name,
      image_url,
      source_url,
      personal_note,
    } = req.body;

    if (!external_recipe_id || !recipe_name) {
      return res.status(400).json({
        message: "ID resep dan nama resep wajib diisi",
      });
    }

    // Memeriksa apakah resep sudah menjadi favorit
    const existingFavorite = await pool.query(
      `SELECT id
       FROM favorite_recipes
       WHERE user_id = $1 AND external_recipe_id = $2`,
      [req.user.id, external_recipe_id]
    );

    if (existingFavorite.rows.length > 0) {
      return res.status(409).json({
        message: "Resep sudah ada di daftar favorit",
      });
    }

    const result = await pool.query(
      `INSERT INTO favorite_recipes
      (user_id, external_recipe_id, recipe_name, image_url, source_url, personal_note)
      VALUES ($1, $2, $3, $4, $5, $6)
      RETURNING *`,
      [
        req.user.id,
        external_recipe_id,
        recipe_name,
        image_url || null,
        source_url || null,
        personal_note || null,
      ]
    );

    res.status(201).json({
      message: "Resep berhasil ditambahkan ke favorit",
      data: result.rows[0],
    });
  } catch (error) {
    res.status(500).json({
      message: "Gagal menambahkan resep favorit",
      error: error.message,
    });
  }
};

// UPDATE: Mengubah catatan pribadi resep
const updateFavorite = async (req, res) => {
  try {
    const { id } = req.params;
    const { personal_note } = req.body;

    const result = await pool.query(
      `UPDATE favorite_recipes
       SET personal_note = $1
       WHERE id = $2 AND user_id = $3
       RETURNING *`,
      [personal_note || null, id, req.user.id]
    );

    if (result.rows.length === 0) {
      return res.status(404).json({
        message: "Resep favorit tidak ditemukan",
      });
    }

    res.status(200).json({
      message: "Catatan resep berhasil diperbarui",
      data: result.rows[0],
    });
  } catch (error) {
    res.status(500).json({
      message: "Gagal memperbarui catatan resep",
      error: error.message,
    });
  }
};

// DELETE: Menghapus resep favorit
const deleteFavorite = async (req, res) => {
  try {
    const { id } = req.params;

    const result = await pool.query(
      `DELETE FROM favorite_recipes
       WHERE id = $1 AND user_id = $2
       RETURNING *`,
      [id, req.user.id]
    );

    if (result.rows.length === 0) {
      return res.status(404).json({
        message: "Resep favorit tidak ditemukan",
      });
    }

    res.status(200).json({
      message: "Resep berhasil dihapus dari favorit",
      data: result.rows[0],
    });
  } catch (error) {
    res.status(500).json({
      message: "Gagal menghapus resep favorit",
      error: error.message,
    });
  }
};

module.exports = {
  getFavorites,
  createFavorite,
  updateFavorite,
  deleteFavorite,
};
