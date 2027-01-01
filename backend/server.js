const express = require('express');
const cors = require('cors');
const fs = require('fs');
const crypto = require('crypto');

const app = express();
const PORT = process.env.PORT || 5000;

app.use(cors());
app.use(express.json());

// Shows every request that reaches the server
app.use((req, res, next) => { console.log(req.method, req.url); next(); });

// Users are saved in users.json
const FILE = __dirname + '/users.json';
const users = fs.existsSync(FILE) ? JSON.parse(fs.readFileSync(FILE, 'utf8')) : [];
const hash = (password, salt) => crypto.scryptSync(String(password), salt, 32).toString('hex');
const publicUser = u => ({ name: u.name, phone: u.phone, email: u.email, role: "Member" });

// Mock In-Memory Database
const books = [
  { id: 1, title: "Atomic Habits", author: "James Clear", category: "Self-help", pricePerWeek: 30, available: true, description: "An easy and proven way to build good habits and break bad ones." },
  { id: 2, title: "Things Fall Apart", author: "Chinua Achebe", category: "Fiction", pricePerWeek: 20, available: true, description: "A classic African novel chronicling pre-colonial life in Nigeria." },
  { id: 3, title: "Fiker Eske Mekabir", author: "Haddis Alemayehu", category: "Fiction", pricePerWeek: 25, available: false, description: "The premier Amharic romance and social novel of Ethiopian literature." },
  { id: 4, title: "The Alchemist", author: "Paulo Coelho", category: "Fiction", pricePerWeek: 20, available: true, description: "A story about following your dreams and listening to your heart." },
  { id: 5, title: "Deep Work", author: "Cal Newport", category: "Self-help", pricePerWeek: 28, available: true, description: "Rules for focused success in a distracted world." },
  { id: 6, title: "Sapiens", author: "Yuval Noah Harari", category: "History", pricePerWeek: 35, available: true, description: "A brief history of humankind." },
  { id: 7, title: "Rich Dad Poor Dad", author: "Robert Kiyosaki", category: "Business", pricePerWeek: 25, available: false, description: "What the rich teach their kids about money." },
  { id: 8, title: "The Lean Startup", author: "Eric Ries", category: "Business", pricePerWeek: 30, available: true, description: "How today's entrepreneurs use continuous innovation to create successful businesses." }
];

const rentals = [
  { id: 101, title: "Atomic Habits", author: "James Clear", category: "Self-help", weeks: 2, totalPrice: 60, status: 0, dueText: "Due in 9 days" },
  { id: 102, title: "The Alchemist", author: "Paulo Coelho", category: "Fiction", weeks: 1, totalPrice: 20, status: 1, dueText: "Due tomorrow" },
  { id: 103, title: "Sapiens", author: "Yuval Noah Harari", category: "History", weeks: 4, totalPrice: 140, status: 0, dueText: "Due in 21 days" },
  { id: 104, title: "Deep Work", author: "Cal Newport", category: "Self-help", weeks: 2, totalPrice: 56, status: 2, dueText: "Returned on 20 Nov" }
];

// Health Check
app.get('/', (req, res) => {
  res.json({ message: "HUBC API Backend Server is running!", version: "1.0.0" });
});

// Authentication Routes
app.post('/api/v1/auth/register', (req, res) => {
  const { fullName, phone, email, password } = req.body;
  if (!fullName || !phone || !password) {
    return res.status(400).json({ error: "Full name, phone, and password are required" });
  }
  if (users.some(u => u.phone === phone || (email && u.email === email))) {
    return res.status(409).json({ error: "Account already exists" });
  }
  const salt = crypto.randomBytes(16).toString('hex');
  const user = { name: fullName, phone, email: email || "", salt, password: hash(password, salt) };
  users.push(user);
  fs.writeFileSync(FILE, JSON.stringify(users, null, 2));
  res.json({ message: "Registration successful", token: "hubc_demo_token", user: publicUser(user) });
});

app.post('/api/v1/auth/login', (req, res) => {
  const { identifier, password } = req.body;
  if (!identifier || !password) {
    return res.status(400).json({ error: "Phone/Email and password are required" });
  }
  const user = users.find(u => u.phone === identifier || u.email === identifier);
  if (!user || hash(password, user.salt) !== user.password) {
    return res.status(401).json({ error: "Wrong phone/email or password" });
  }
  res.json({ message: "Login successful", token: "hubc_demo_token", user: publicUser(user) });
});

// Books API
app.get('/api/v1/books', (req, res) => {
  const { category, q } = req.query;
  let result = books;

  if (category && category !== 'All') {
    result = result.filter(b => b.category.toLowerCase() === category.toLowerCase());
  }
  if (q) {
    const search = q.toLowerCase();
    result = result.filter(b => b.title.toLowerCase().includes(search) || b.author.toLowerCase().includes(search));
  }

  res.json(result);
});

app.get('/api/v1/books/:id', (req, res) => {
  const book = books.find(b => b.id === parseInt(req.params.id));
  if (!book) return res.status(404).json({ error: "Book not found" });
  res.json(book);
});

// Rentals API
app.get('/api/v1/rentals', (req, res) => {
  res.json(rentals);
});

app.post('/api/v1/rentals', (req, res) => {
  const { title, author, category, weeks, pricePerWeek } = req.body;
  const newRental = {
    id: Date.now(),
    title: title || "Rented Book",
    author: author || "Author",
    category: category || "General",
    weeks: weeks || 1,
    totalPrice: (pricePerWeek || 25) * (weeks || 1),
    status: 0,
    dueText: `Due in ${7 * (weeks || 1)} days`
  };

  rentals.unshift(newRental);
  res.status(201).json({ message: "Rental request created successfully", rental: newRental });
});

// User Profile API (still sample data)
app.get('/api/v1/users/me', (req, res) => {
  res.json({
    name: "Abigiya Eyasu",
    phone: "+251 911 234 567",
    email: "abigiya@hubc.app",
    role: "Book Reader",
    memberSince: "November 2024"
  });
});

app.listen(PORT, () => {
  console.log(`HUBC Backend Server running on http://localhost:${PORT}`);
});