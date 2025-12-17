# 📚 Bookstore Application

Hey! This is a full-stack online bookstore I built with Spring Boot and React. It's got everything you'd expect from a modern e-commerce app - user authentication, a shopping cart, order management, and an admin panel to manage the inventory.

## What's Inside

### Backend Features
The backend is built with Spring Boot and handles all the business logic:
- User authentication with JWT tokens
- Role-based access (regular users and admins)
- Password reset via email (Gmail integration)
- Book management with full CRUD operations
- Shopping cart that remembers your items
- Order processing with status tracking
- MySQL database for persistence
- Comprehensive tests using JUnit and Mockito

### Frontend Features
The React frontend provides a smooth user experience:
- Clean, modern UI inspired by Workik's design
- Dark mode toggle (because dark mode is life!)
- Login and signup with proper validation
- Browse books with search and category filters
- Shopping cart with real-time updates
- Smart stock management - can't add more than available
- Checkout and order history
- Profile management
- Admin dashboard with stats
- Fully responsive design for mobile and desktop

## Tech Stack

**Backend:**
- Java 17 with Spring Boot 3.2
- Spring Security for authentication
- Spring Data JPA + MySQL
- JWT tokens for session management
- JavaMailSender for password resets
- Tested with JUnit 5 and Mockito

**Frontend:**
- React 18 with functional components and hooks
- React Router for navigation
- Axios for API calls
- React Toastify for notifications
- Custom CSS with a modern design system

**DevOps:**
- Docker for containerization
- Docker Compose for easy deployment
- Multi-stage builds for optimized images
- Nginx to serve the frontend

## What You Need

Before you start, make sure you have:
- **Docker Desktop** installed and running (easiest way)
- OR if you want to run manually:
  - Java 17 or newer
  - Node.js 18 or newer
  - MySQL 8.0
  - Maven 3.9+

## Getting Started (The Easy Way)

If you have Docker installed, this is super simple:

```bash
# Clone the repo
git clone <your-repo-url>
cd bookstore-app

# Start everything
docker-compose up -d

# Wait about 30 seconds for everything to start, then open your browser
```

That's it! Open **http://localhost:3000** and you're good to go.

### First Time Setup

When you first access the app:
1. You'll see the login page
2. Login with the default admin account:
   - Username: `admin`
   - Password: `admin123`
3. Or click "Sign up" to create your own account

### Stopping the App

```bash
# Stop everything
docker-compose down

# Stop and wipe all data (fresh start)
docker-compose down -v
```

## Running Without Docker (Development Mode)

If you prefer to run things manually:

### Backend

First, create the MySQL database:
```bash
mysql -u root -p
CREATE DATABASE bookstore_db;
exit;
```

Then update `backend/src/main/resources/application.properties` with your MySQL credentials:
```properties
spring.datasource.username=root
spring.datasource.password=your_mysql_password
```

Now start the backend:
```bash
cd backend
mvn clean install
mvn spring-boot:run
```

The API will be available at **http://localhost:8080**

### Frontend

In a new terminal:
```bash
cd frontend
npm install
npm start
```

The app will open at **http://localhost:3000**

## 🧪 Running Tests

### Backend Tests
```bash
cd backend
mvn test
```

This runs:
- Unit tests for services (Mockito)
- Integration tests for controllers (Spring Test)

### Frontend Tests
```bash
cd frontend
npm test
```

## 📁 Project Structure

```
bookstore-app/
├── backend/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/bookstore/
│   │   │   │   ├── entity/          # JPA entities
│   │   │   │   ├── repository/      # Data repositories
│   │   │   │   ├── service/         # Business logic
│   │   │   │   ├── controller/      # REST controllers
│   │   │   │   ├── security/        # JWT & Security config
│   │   │   │   ├── dto/             # Data transfer objects
│   │   │   │   ├── config/          # Application config
│   │   │   │   └── exception/       # Exception handlers
│   │   │   └── resources/
│   │   │       └── application.properties
│   │   └── test/                    # Unit & integration tests
│   ├── Dockerfile
│   └── pom.xml
├── frontend/
│   ├── public/
│   ├── src/
│   │   ├── components/              # Reusable components
│   │   ├── context/                 # React context (Auth, Cart)
│   │   ├── pages/                   # Page components
│   │   │   ├── admin/               # Admin pages
│   │   │   ├── Login.js
│   │   │   ├── Signup.js
│   │   │   ├── Home.js
│   │   │   ├── Cart.js
│   │   │   ├── Orders.js
│   │   │   └── Profile.js
│   │   ├── services/                # API services
│   │   └── App.js
│   ├── Dockerfile
│   ├── nginx.conf
│   └── package.json
├── docker-compose.yml
└── README.md
```

## 🔑 API Endpoints

### Authentication
- `POST /api/auth/login` - User login
- `POST /api/auth/signup` - User registration
- `POST /api/auth/password-reset/request` - Request password reset
- `POST /api/auth/password-reset/confirm` - Confirm password reset

### Books
- `GET /api/books` - Get all books (authenticated)
- `GET /api/books/available` - Get available books
- `GET /api/books/{id}/view` - Get book details (public)
- `GET /api/books/search?keyword=` - Search books
- `GET /api/books/categories` - Get all categories

### Admin - Books
- `POST /api/admin/books` - Create book (admin only)
- `PUT /api/admin/books/{id}` - Update book (admin only)
- `DELETE /api/admin/books/{id}` - Delete book (admin only)

### Cart
- `GET /api/cart` - Get user cart
- `POST /api/cart/add?bookId=&quantity=` - Add to cart
- `PUT /api/cart/items/{id}?quantity=` - Update cart item
- `DELETE /api/cart/items/{id}` - Remove from cart
- `DELETE /api/cart/clear` - Clear cart

### Orders
- `POST /api/orders/checkout` - Create order
- `GET /api/orders` - Get user orders
- `GET /api/orders/{id}` - Get order details
- `GET /api/orders/all` - Get all orders (admin only)
- `PUT /api/orders/{id}/status?status=` - Update order status (admin only)

### User
- `GET /api/users/profile` - Get user profile
- `PUT /api/users/profile` - Update user profile

## 🎨 Design System

The frontend uses a Workik-inspired design system with:
- **Primary colors**: Deep purple/blue gradient
- **Accent colors**: Vibrant purple
- **Modern components**: Cards, buttons, forms with smooth transitions
- **Responsive design**: Mobile-first approach
- **Consistent spacing**: Using CSS custom properties

## 🔒 Security Features

- JWT token-based authentication
- Password encryption with BCrypt
- Role-based authorization (ADMIN, USER)
- CORS configuration
- Request validation with Bean Validation
- SQL injection prevention with JPA
- XSS protection headers

## 📊 Database Schema

- **users** - User accounts
- **roles** - User roles (ADMIN, USER)
- **user_roles** - Many-to-many relationship
- **books** - Book inventory
- **carts** - Shopping carts
- **cart_items** - Cart line items
- **orders** - Customer orders
- **order_items** - Order line items

## 🐛 Troubleshooting

### Port already in use
```bash
# Check and kill process using port
# Windows
netstat -ano | findstr :8080
taskkill /PID <PID> /F

# Linux/Mac
lsof -ti:8080 | xargs kill -9
```

### MySQL connection issues
- Ensure MySQL is running
- Check credentials in application.properties
- Verify database exists

### Docker issues
```bash
# View logs
docker-compose logs backend
docker-compose logs frontend
docker-compose logs mysql

# Rebuild containers
docker-compose up --build
```

## 📝 Future Enhancements

- [ ] Payment gateway integration
- [ ] Book reviews and ratings
- [ ] Wishlist functionality
- [ ] Email notifications
- [ ] Advanced search filters
- [ ] Book recommendations
- [ ] Image upload for books
- [ ] Sales analytics dashboard

## 👥 User Roles

### USER
- Browse books
- Add to cart
- Place orders
- View order history
- Manage profile

### ADMIN
- All USER permissions
- Manage books (CRUD)
- View all orders
- Update order statuses
- Access admin dashboard

## 📄 License

This project is created for educational purposes.

## 🤝 Contributing

Contributions are welcome! Please feel free to submit a Pull Request.

## 📧 Support

For issues and questions, please create an issue in the repository.

---

**Happy Coding! 📚✨**
