const pool = require("../config/database");

// GET: Menampilkan semua bahan milik pengguna
const getIngredients = async (req, res) => {
  try {
    const { search } = req.query;

    let query = `
      SELECT *
      FROM ingredients
      WHERE user_id = $1
    `;

    const values = [req.user.id];

    if (search) {
      query += ` AND name ILIKE $2`;
      values.push(`%${search}%`);
    }

    query += ` ORDER BY id DESC`;

    const result = await pool.query(query, values);

    res.status(200).json({
      message: "Berhasil mengambil data bahan",
      data: result.rows,
    });
  } catch (error) {
    res.status(500).json({
      message: "Gagal mengambil data bahan",
      error: error.message,
    });
  }
};

// POST: Menambahkan bahan baru
const createIngredient = async (req, res) => {
  try {
    const {
      category,
      name,
      default_unit,
      photo_path,
      quantity,
      unit,
      received_date,
      expiry_date,
    } = req.body;

    if (!category || !name || !default_unit || quantity === undefined || !unit) {
      return res.status(400).json({
        message: "Category, name, default_unit, quantity, dan unit wajib diisi",
      });
    }

    if (Number(quantity) < 0 || !Number.isFinite(Number(quantity))) {
      return res.status(400).json({
        message: "Quantity harus berupa angka dan tidak boleh negatif",
      });
    }

    const result = await pool.query(
      `INSERT INTO ingredients
      (user_id, category, name, default_unit, photo_path, quantity, unit, received_date, expiry_date)
      VALUES ($1, $2, $3, $4, $5, $6, $7, $8, $9)
      RETURNING *`,
      [
        req.user.id,
        category,
        name,
        default_unit,
        photo_path || null,
        quantity,
        unit,
        received_date || null,
        expiry_date || null,
      ]
    );

    res.status(201).json({
      message: "Bahan berhasil ditambahkan",
      data: result.rows[0],
    });
  } catch (error) {
    res.status(500).json({
      message: "Gagal menambahkan bahan",
      error: error.message,
    });
  }
};

// PUT: Mengubah data bahan
const updateIngredient = async (req, res) => {
  try {
    const { id } = req.params;
    const {
      category,
      name,
      default_unit,
      photo_path,
      quantity,
      unit,
      received_date,
      expiry_date,
    } = req.body;

    if (
      !category ||
      !name ||
      !default_unit ||
      quantity === undefined ||
      !unit
    ) {
      return res.status(400).json({
        message: "Category, name, default_unit, quantity, dan unit wajib diisi",
      });
    }

    if (Number(quantity) < 0 || !Number.isFinite(Number(quantity))) {
      return res.status(400).json({
        message: "Quantity harus berupa angka dan tidak boleh negatif",
      });
    }

    const result = await pool.query(
      `UPDATE ingredients
       SET category = $1,
           name = $2,
           default_unit = $3,
           photo_path = $4,
           quantity = $5,
           unit = $6,
           received_date = $7,
           expiry_date = $8
       WHERE id = $9 AND user_id = $10
       RETURNING *`,
      [
        category,
        name,
        default_unit,
        photo_path || null,
        quantity,
        unit,
        received_date || null,
        expiry_date || null,
        id,
        req.user.id,
      ]
    );

    if (result.rows.length === 0) {
      return res.status(404).json({
        message: "Bahan tidak ditemukan",
      });
    }


    // Jika stok bahan menjadi 0, tambahkan otomatis ke daftar belanja
    if (Number(result.rows[0].quantity) === 0) {
    const ingredient = result.rows[0];

    await pool.query(
    `INSERT INTO shopping_items
    (user_id, ingredient_id, name, quantity, unit, source)
    SELECT $1, $2, $3, $4, $5, 'automatic'
    WHERE NOT EXISTS (
      SELECT 1
      FROM shopping_items
      WHERE user_id = $1
        AND ingredient_id = $2
        AND source = 'automatic'
    )`,
    [
      req.user.id,
      ingredient.id,
      ingredient.name,
      1,
      ingredient.default_unit,
    ]
  );
}


    res.status(200).json({
      message: "Bahan berhasil diperbarui",
      data: result.rows[0],
    });
  } catch (error) {
    res.status(500).json({
      message: "Gagal memperbarui bahan",
      error: error.message,
    });
  }
};

// DELETE: Menghapus bahan
const deleteIngredient = async (req, res) => {
  try {
    const { id } = req.params;

    const result = await pool.query(
      `DELETE FROM ingredients
       WHERE id = $1 AND user_id = $2
       RETURNING *`,
      [id, req.user.id]
    );

    if (result.rows.length === 0) {
      return res.status(404).json({
        message: "Bahan tidak ditemukan",
      });
    }

    res.status(200).json({
      message: "Bahan berhasil dihapus",
    });
  } catch (error) {
    res.status(500).json({
      message: "Gagal menghapus bahan",
      error: error.message,
    });
  }
};

module.exports = {
  getIngredients,
  createIngredient,
  updateIngredient,
  deleteIngredient,
};
