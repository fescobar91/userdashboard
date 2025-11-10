# Frontend - Angular User Dashboard

Modern Angular 19 application with TypeScript, providing a complete user interface for user management, authentication, and audit log monitoring.

## **Overview**

This Angular frontend provides:
- **Responsive UI** for user authentication and management
- **Role-based navigation** with admin-specific sections
- **Real-time audit log viewer** for system events
- **JWT token management** with automatic refresh
- **Reactive programming** using RxJS observables

## **Technology Stack**

- **Angular 19.2.15** - Latest Angular framework
- **TypeScript 5.6+** - Type-safe development
- **RxJS** - Reactive programming
- **Angular Router** - Client-side routing
- **Angular Forms** - Template-driven forms
- **Angular HTTP Client** - API communication
- **CSS3** - Modern styling with flexbox/grid

## 🏗️ **Project Structure**

```
src/
├── app/
│   ├── components/           # UI Components
│   │   ├── audit-logs/      # Kafka audit log viewer (Admin only)
│   │   ├── dashboard/       # User profile dashboard
│   │   ├── layout/          # Main layout with navigation
│   │   ├── login/           # Authentication form
│   │   ├── register/        # User registration form
│   │   └── user-management/ # CRUD operations (Admin only)
│   │
│   ├── services/            # Business Logic
│   │   └── auth.service.ts  # Authentication & user management
│   │
│   ├── models/              # TypeScript Interfaces
│   │   └── user.model.ts    # User-related interfaces
│   │
│   ├── guards/              # Route Protection
│   │   ├── auth.guard.ts    # Authentication guard
│   │   └── admin.guard.ts   # Admin role guard
│   │
│   ├── app.component.ts     # Root component
│   ├── app.config.ts        # Application configuration
│   └── app.routes.ts        # Route configuration
│
├── index.html               # Main HTML template
├── main.ts                  # Application bootstrap
└── styles.css               # Global styles
```

## **Quick Start**

### **Prerequisites**
- Node.js (v18+)
- npm (v9+)
- Backend services running (see main README)

### **Installation & Development**
```bash
# Navigate to frontend directory
cd frontend

# Install dependencies
npm install

# Start development server
npm start

# Open browser to http://localhost:4200
```

### **Available Scripts**
```bash
npm start          # Start dev server (http://localhost:4200)
npm run build      # Build for production
npm run watch      # Build in watch mode
npm run test       # Run unit tests
npm run serve      # Serve production build
```

## **Authentication Flow**

### **Login Process**
1. User enters credentials in `/login`
2. `AuthService.login()` sends request to backend
3. JWT token stored in `localStorage`
4. User data fetched and stored
5. Navigation guards activated
6. Role-based menu items appear

### **Token Management**
```typescript
// AuthService handles token lifecycle
localStorage.setItem('token', response.token);
localStorage.setItem('role', response.role);
localStorage.setItem('user', JSON.stringify(user));
```

### **Route Protection**
```typescript
// Routes with guards
{
  path: 'dashboard',
  component: DashboardComponent,
  canActivate: [authGuard]
},
{
  path: 'audit-logs',
  component: AuditLogsComponent,
  canActivate: [authGuard]  // Admin check inside component
}
```

## **Components**

### **1. Layout Component**
- **Purpose:** Main application shell with navigation
- **Features:**
  - Responsive header with user info
  - Role-based navigation menu
  - Logout functionality
- **Routes:** Used by all authenticated pages

### **2. Login Component**
- **Purpose:** User authentication
- **Features:**
  - Email/password form validation
  - JWT token handling
  - Error message display
  - Link to registration
- **Route:** `/login`

### **3. Register Component**
- **Purpose:** New user registration
- **Features:**
  - Form validation (name, email, password)
  - Automatic login after registration
  - Link to login page
- **Route:** `/register`

### **4. Dashboard Component**
- **Purpose:** User profile view
- **Features:**
  - Display user information
  - Profile avatar with initials
  - Role badge display
- **Route:** `/dashboard` (default)
- **Access:** All authenticated users

### **5. User Management Component**
- **Purpose:** Admin CRUD operations
- **Features:**
  - Create new users
  - List all users in table
  - Edit user details inline
  - Delete users
  - Real-time feedback messages
- **Route:** `/users`
- **Access:** Admin only (protected by `adminGuard`)

### **6. Audit Logs Component**
- **Purpose:** View Kafka event logs
- **Features:**
  - Real-time audit log display
  - Event type filtering and styling
  - JSON payload viewer
  - Admin verification with localStorage
  - Expandable event details
- **Route:** `/audit-logs`
- **Access:** Admin only (verified in component)

## **Security Implementation**

### **Route Guards**

#### **Auth Guard**
```typescript
export const authGuard: CanActivateFn = (route, state) => {
  const authService = inject(AuthService);
  const router = inject(Router);

  if (authService.isLoggedIn()) {
    return true;
  }
  
  router.navigate(['/login']);
  return false;
};
```

#### **Admin Guard**
```typescript
export const adminGuard: CanActivateFn = (route, state) => {
  const authService = inject(AuthService);
  const router = inject(Router);

  if (authService.isLoggedIn() && authService.isAdmin()) {
    return true;
  }
  
  router.navigate(['/dashboard']);
  return false;
};
```

### **HTTP Interceptors**
JWT tokens are automatically added to requests:
```typescript
const headers = new HttpHeaders().set('Authorization', `Bearer ${token}`);
```

## **Testing Scenarios**

### **Authentication Testing**
1. **Valid Login:**
   - Email: `admin@example.com`
   - Password: `admin123`
   - Expected: Redirect to dashboard, admin menu visible

2. **Invalid Login:**
   - Wrong credentials
   - Expected: Error message displayed

3. **Registration:**
   - New user details
   - Expected: Account created, automatic login

### **Admin Features Testing**
1. **User Management:**
   - Create user → Verify in list
   - Edit user → Check updated data
   - Delete user → Confirm removal

2. **Audit Logs:**
   - Perform user operations
   - Check audit logs for events
   - Expand JSON payloads

### **Route Protection Testing**
1. **Without Login:**
   - Try accessing `/dashboard`
   - Expected: Redirect to `/login`

2. **Non-Admin User:**
   - Try accessing `/users`
   - Expected: Redirect to `/dashboard`

## **Development Commands**

This project was generated using [Angular CLI](https://github.com/angular/angular-cli) version 19.1.8.

### **Development server**
To start a local development server, run:
```bash
ng serve
# or
npm start
```

Once the server is running, open your browser and navigate to `http://localhost:4200/`. The application will automatically reload whenever you modify any of the source files.

### **Code scaffolding**
Angular CLI includes powerful code scaffolding tools. To generate a new component, run:
```bash
ng generate component component-name
```

For a complete list of available schematics (such as `components`, `directives`, or `pipes`), run:
```bash
ng generate --help
```

### **Building**
To build the project run:
```bash
ng build
```

This will compile your project and store the build artifacts in the `dist/` directory. By default, the production build optimizes your application for performance and speed.

### **Running unit tests**
To execute unit tests with the [Karma](https://karma-runner.github.io) test runner, use the following command:
```bash
ng test
```

### **Running end-to-end tests**
For end-to-end (e2e) testing, run:
```bash
ng e2e
```

Angular CLI does not come with an end-to-end testing framework by default. You can choose one that suits your needs.

## **Common Issues & Solutions**

### **CORS Errors**
```typescript
// Backend CORS configuration handles:
allowedOrigins: ['http://localhost:4200']
```

### **Token Expiration**
```typescript
// AuthService automatically handles logout on token errors
error: () => this.logout()
```

### **Route Guards Not Working**
```typescript
// Ensure guards are properly imported in routes
import { authGuard } from './guards/auth.guard';
```

## **Build & Deployment**

### **Development Build**
```bash
npm run build
# Output in dist/ directory
```

### **Production Build**
```bash
npm run build -- --configuration=production
# Optimized build with minification
```

### **Static File Serving**
```bash
npm run serve
# Serves dist/ files on http://localhost:4000
```

## **Additional Resources**

For more information on using the Angular CLI, including detailed command references, visit the [Angular CLI Overview and Command Reference](https://angular.dev/tools/cli) page.

---

**Built with using Angular 19**
