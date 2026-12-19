const pool = require("../config/database");

// GET: Menampilkan daftar belanja milik pengguna
const getShoppingItems = async (req, res) => {
  try {
    const { search } = req.query;

    let query = `
      SELECT *
      FROM shopping_items
      WHERE user_id = $1
    `;

    const values = [req.user.id];

    // Jika ada pencarian berdasarkan nama bahan
    if (search) {
      query += ` AND name ILIKE $2`;
      values.push(`%${search}%`);
    }

    query += ` ORDER BY id DESC`;

    const result = await pool.query(query, values);

    res.status(200).json({
      message: "Berhasil mengambil daftar belanja",
      data: result.rows,
    });
  } catch (error) {
    res.status(500).json({
      message: "Gagal mengambil daftar belanja",
      error: error.message,
    });
  }
};


 // POST: Menambahkan item belanja secara manual
const createShoppingItem = async (req, res) => {
  try {
    const { name, quantity, unit } = req.body;

    if (!name || quantity === undefined || !unit) {
      return res.status(400).json({
        message: "Nama, quantity, dan unit wajib diisi",
      });
    }

    if (Number(quantity) <= 0 || !Number.isFinite(Number(quantity))) {
      return res.status(400).json({
        message: "Quantity harus berupa angka lebih dari 0",
      });
    }

    const result = await pool.query(
      `INSERT INTO shopping_items
      (user_id, ingredient_id, name, quantity, unit, source)
      VALUES ($1, NULL, $2, $3, $4, 'manual')
      RETURNING *`,
      [req.user.id, name, quantity, unit]
    );

    res.status(201).json({
      message: "Item belanja berhasil ditambahkan",
      data: result.rows[0],
    });
  } catch (error) {
    res.status(500).json({
      message: "Gagal menambahkan item belanja",
      error: error.message,
    });
  }
};


 // PUT: Mengubah item belanja
const updateShoppingItem = async (req, res) => {
  try {
    const { id } = req.params;
    const { name, quantity, unit } = req.body;

    if (!name || quantity === undefined || !unit) {
      return res.status(400).json({
        message: "Nama, quantity, dan unit wajib diisi",
      });
    }

    if (Number(quantity) <= 0 || !Number.isFinite(Number(quantity))) {
      return res.status(400).json({
        message: "Quantity harus berupa angka lebih dari 0",
      });
    }

    const result = await pool.query(
      `UPDATE shopping_items
       SET name = $1,
           quantity = $2,
           unit = $3
       WHERE id = $4 AND user_id = $5
       RETURNING *`,
      [name, quantity, unit, id, req.user.id]
    );

    if (result.rows.length === 0) {
      return res.status(404).json({
        message: "Item belanja tidak ditemukan",
      });
    }

    res.status(200).json({
      message: "Item belanja berhasil diperbarui",
      data: result.rows[0],
    });
  } catch (error) {
    res.status(500).json({
      message: "Gagal memperbarui item belanja",
      error: error.message,
    });
  }
};

// DELETE: Menghapus item belanja
const deleteShoppingItem = async (req, res) => {
  try {
    const { id } = req.params;

    const result = await pool.query(
      `DELETE FROM shopping_items
       WHERE id = $1 AND user_id = $2
       RETURNING *`,
      [id, req.user.id]
    );

    if (result.rows.length === 0) {
      return res.status(404).json({
        message: "Item belanja tidak ditemukan",
      });
    }

    res.status(200).json({
      message: "Item belanja berhasil dihapus",
      data: result.rows[0],
    });
  } catch (error) {
    res.status(500).json({
      message: "Gagal menghapus item belanja",
      error: error.message,
    });
  }
};

module.exports = {
  getShoppingItems,
  createShoppingItem,
  updateShoppingItem,
  deleteShoppingItem,
};
