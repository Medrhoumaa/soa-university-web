const express = require('express');
const cors = require('cors');
const { Pool } = require('pg');

const app = express();
app.use(express.json());
app.use(cors());

const pool = new Pool({
  host: process.env.DB_HOST || 'db',
  port: Number(process.env.DB_PORT || 5432),
  user: process.env.DB_USER || 'postgres',
  password: process.env.DB_PASSWORD || 'postgres',
  database: process.env.DB_NAME || 'soa_db',
});

async function ensureTable() {
  await pool.query(`
    CREATE TABLE IF NOT EXISTS students (
      id SERIAL PRIMARY KEY,
      first_name TEXT NOT NULL,
      last_name TEXT NOT NULL,
      email TEXT UNIQUE NOT NULL
    );
  `);
  console.log('Student table ensured');
}

app.get('/students', async (req, res) => {
  const { rows } = await pool.query('SELECT id, first_name, last_name, email FROM students ORDER BY id ASC');
  res.json(rows);
});

app.post('/students', async (req, res) => {
  // accept both snake_case and camelCase
  const first_name = req.body.first_name ?? req.body.firstName;
  const last_name = req.body.last_name ?? req.body.lastName;
  const email = req.body.email;

  if (!first_name || !last_name || !email) {
    return res.status(400).json({ error: 'Missing fields: first_name/last_name/email' });
  }

  try {
    const { rows } = await pool.query(
      'INSERT INTO students (first_name, last_name, email) VALUES ($1,$2,$3) RETURNING id, first_name, last_name, email',
      [first_name, last_name, email]
    );
    res.status(201).json(rows[0]);
  } catch (err) {
    if (String(err.code) === '23505') {
      return res.status(409).json({ error: 'Email already exists' });
    }
    console.error(err);
    res.status(500).json({ error: 'Internal Server Error' });
  }
});

app.get('/students/:id', async (req, res) => {
  const id = Number(req.params.id);
  const { rows } = await pool.query('SELECT id, first_name, last_name, email FROM students WHERE id=$1', [id]);
  if (!rows[0]) return res.status(404).json({ error: 'Not found' });
  res.json(rows[0]);
});

app.get('/health', async (req, res) => {
  try {
    await pool.query('SELECT 1');
    res.json({ status: 'ok' });
  } catch {
    res.status(500).json({ status: 'db_error' });
  }
});

const port = Number(process.env.PORT || 3001);

ensureTable()
  .then(() => {
    app.listen(port, () => console.log(`Student service listening on port ${port}`));
  })
  .catch((e) => {
    console.error('Failed to init DB', e);
    process.exit(1);
  });
