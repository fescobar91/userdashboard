# 🤝 Contributing Guide

Thank you for your interest in contributing to User Dashboard! This guide will help you understand how to contribute effectively to the project.

## 📋 Table of Contents

- [Code of Conduct](#code-of-conduct)
- [How Can I Contribute?](#how-can-i-contribute)
- [Style Guide](#style-guide)
- [Pull Request Process](#pull-request-process)
- [Commit Structure](#commit-structure)

## 📜 Code of Conduct

This project and all participants are governed by a code of conduct. By participating, you are expected to uphold this code. Please report unacceptable behavior.

## 🎯 How Can I Contribute?

### Reporting Bugs

If you find a bug, please create an issue with:

- **Descriptive title** that identifies the problem
- **Detailed description** of the bug
- **Steps to reproduce** the problem
- **Expected behavior** vs actual behavior
- **Screenshots** (if applicable)
- **Environment information** (OS, browser, versions)

**Example:**
```markdown
### Description
Login button does not respond to clicks

### Steps to Reproduce
1. Go to login page
2. Fill in email and password
3. Click "Login" button
4. Nothing happens

### Expected Behavior
Should redirect to dashboard after authentication

### Environment
- OS: Windows 10
- Browser: Chrome 120
- Project Version: 1.0.0
```

### Suggesting Enhancements

To suggest new features:

1. **Check** that no similar suggestion exists
2. **Create an issue** with the `enhancement` tag
3. **Clearly describe** the proposed enhancement
4. **Explain why** it would be useful

### Pull Requests

1. **Fork** the repository
2. **Create a branch** from `main`
3. **Make your changes**
4. **Write/update tests**
5. **Ensure** everything compiles
6. **Create the Pull Request**

## 🎨 Style Guide

### Backend (Java/Spring Boot)

#### Code Conventions

```java
// ✅ CORRECT: Descriptive names, PascalCase for classes
public class UserManagementService {
    
    // camelCase for methods and variables
    private final UserRepository userRepository;
    
    // Constants in UPPER_SNAKE_CASE
    private static final int MAX_LOGIN_ATTEMPTS = 3;
    
    public User createUser(UserRequest request) {
        // Validate parameters at the beginning
        if (request == null) {
            throw new IllegalArgumentException("Request cannot be null");
        }
        
        // Clear and concise logic
        User user = new User();
        user.setName(request.getName());
        user.setEmail(request.getEmail());
        
        return userRepository.save(user);
    }
}
```

```java
// ❌ INCORRECT: Non-descriptive names, inconsistent format
public class usrSvc {
    public User create(UserRequest r) {
        User u = new User();
        u.setName(r.getName());
        return repo.save(u);
    }
}
```

#### Class Structure

```java
@Service
public class UserService {
    // 1. Constants
    private static final Logger log = LoggerFactory.getLogger(UserService.class);
    
    // 2. Instance variables
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    
    // 3. Constructor
    public UserService(UserRepository userRepository, 
                      PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }
    
    // 4. Public methods
    public User createUser(UserRequest request) {
        // implementation
    }
    
    // 5. Private methods
    private void validateUser(User user) {
        // implementation
    }
}
```

#### Exception Handling

```java
// ✅ CORRECT: Specific exceptions
@PostMapping("/users")
public ResponseEntity<User> createUser(@Valid @RequestBody UserRequest request) {
    try {
        User user = userService.createUser(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(user);
    } catch (UserAlreadyExistsException e) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(null);
    }
}

// ❌ INCORRECT: Catching generic Exception
try {
    // code
} catch (Exception e) {
    e.printStackTrace(); // Don't do this!
}
```

### Frontend (Angular/TypeScript)

#### Code Conventions

```typescript
// ✅ CORRECT: Well-structured component
@Component({
  selector: 'app-user-list',
  standalone: true,
  imports: [CommonModule, RouterModule],
  templateUrl: './user-list.component.html',
  styleUrls: ['./user-list.component.css']
})
export class UserListComponent implements OnInit {
  // Public properties first
  users: User[] = [];
  isLoading = false;
  errorMessage = '';
  
  // Private properties after
  private readonly destroy$ = new Subject<void>();
  
  // Constructor with dependencies
  constructor(
    private userService: UserService,
    private router: Router
  ) {}
  
  // Lifecycle hooks
  ngOnInit(): void {
    this.loadUsers();
  }
  
  ngOnDestroy(): void {
    this.destroy$.next();
    this.destroy$.complete();
  }
  
  // Public methods
  loadUsers(): void {
    this.isLoading = true;
    this.userService.getAllUsers()
      .pipe(takeUntil(this.destroy$))
      .subscribe({
        next: (users) => {
          this.users = users;
          this.isLoading = false;
        },
        error: (error) => {
          this.errorMessage = 'Error loading users';
          this.isLoading = false;
        }
      });
  }
  
  // Private methods
  private handleError(error: any): void {
    console.error('Error:', error);
  }
}
```

#### Observables and RxJS

```typescript
// ✅ CORRECT: Unsubscribe to avoid memory leaks
export class MyComponent implements OnInit, OnDestroy {
  private destroy$ = new Subject<void>();
  
  ngOnInit(): void {
    this.userService.getUsers()
      .pipe(takeUntil(this.destroy$))
      .subscribe(users => this.users = users);
  }
  
  ngOnDestroy(): void {
    this.destroy$.next();
    this.destroy$.complete();
  }
}

// ❌ INCORRECT: No unsubscribe
ngOnInit(): void {
  this.userService.getUsers().subscribe(users => this.users = users);
}
```

#### HTML Templates

```html
<!-- ✅ CORRECT: Clear and semantic structure -->
<div class="user-list-container">
  <h2>User Management</h2>
  
  <div *ngIf="isLoading" class="loading">
    Loading...
  </div>
  
  <div *ngIf="errorMessage" class="error-message">
    {{ errorMessage }}
  </div>
  
  <table *ngIf="!isLoading && users.length > 0" class="user-table">
    <thead>
      <tr>
        <th>Name</th>
        <th>Email</th>
        <th>Actions</th>
      </tr>
    </thead>
    <tbody>
      <tr *ngFor="let user of users">
        <td>{{ user.name }}</td>
        <td>{{ user.email }}</td>
        <td>
          <button (click)="editUser(user)">Edit</button>
          <button (click)="deleteUser(user.id)">Delete</button>
        </td>
      </tr>
    </tbody>
  </table>
</div>
```

#### CSS

```css
/* ✅ CORRECT: BEM naming convention */
.user-list-container {
  padding: 20px;
  max-width: 1200px;
  margin: 0 auto;
}

.user-list-container__header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.user-list-container__title {
  font-size: 24px;
  font-weight: bold;
  color: #333;
}

.user-table {
  width: 100%;
  border-collapse: collapse;
}

.user-table th,
.user-table td {
  padding: 12px;
  text-align: left;
  border-bottom: 1px solid #ddd;
}

/* ❌ INCORRECT: Generic names without structure */
.container {
  padding: 20px;
}

.title {
  font-size: 24px;
}

.table {
  width: 100%;
}
```

## 🔄 Pull Request Process

### 1. Preparation

```bash
# Fork and clone
git clone https://github.com/your-username/userdashboard.git
cd userdashboard

# Create branch for your feature
git checkout -b feature/my-new-feature
```

### 2. Development

```bash
# Make changes
# ... edit files ...

# Verify it compiles
cd backend && mvn clean package -DskipTests
cd ../frontend && npm run build
```

### 3. Commits

```bash
# Add changes
git add .

# Commit with descriptive message
git commit -m "feat: add email validation on registration"
```

### 4. Push and PR

```bash
# Push to your fork
git push origin feature/my-new-feature

# Create Pull Request on GitHub
```

### 5. PR Checklist

Before creating the PR, verify:

- [ ] Code compiles without errors
- [ ] Tests pass (if applicable)
- [ ] Documentation is updated
- [ ] Code conventions are followed
- [ ] Changes tested locally
- [ ] Commit message is descriptive

## 📝 Commit Structure

We use [Conventional Commits](https://www.conventionalcommits.org/):

### Format

```
<type>(<scope>): <description>

[optional body]

[optional footer]
```

### Types

- **feat**: New feature
- **fix**: Bug fix
- **docs**: Documentation changes
- **style**: Formatting changes (don't affect logic)
- **refactor**: Code refactoring
- **test**: Add or modify tests
- **chore**: Build, deps changes, etc.

### Examples

```bash
# New feature
git commit -m "feat(auth): add refresh token to login"

# Bug fix
git commit -m "fix(users): correct duplicate email validation"

# Documentation
git commit -m "docs(readme): update installation instructions"

# Refactoring
git commit -m "refactor(services): simplify UserService"

# Tests
git commit -m "test(auth): add integration tests for login"

# Dependency changes
git commit -m "chore(deps): update Angular to v19.2"
```

### Commits with Breaking Changes

```bash
git commit -m "feat(api)!: change response structure of /api/users

BREAKING CHANGE: The /api/users endpoint now returns a paginated object instead of a direct array"
```

## 🧪 Tests

### Backend

```bash
# Run all tests
mvn test

# Run specific test
mvn test -Dtest=UserServiceTest

# With coverage
mvn clean test jacoco:report
```

### Frontend

```bash
# Run tests
npm test

# With coverage
npm test -- --code-coverage
```

### Writing Tests

```java
// Backend - JUnit 5
@Test
void shouldCreateUserSuccessfully() {
    // Given
    UserRequest request = new UserRequest("John", "john@test.com", "pass123", "USER");
    
    // When
    User result = userService.createUser(request);
    
    // Then
    assertNotNull(result.getId());
    assertEquals("John", result.getName());
    assertEquals("john@test.com", result.getEmail());
}
```

```typescript
// Frontend - Jasmine
it('should create user successfully', () => {
  const userRequest: UserRequest = {
    name: 'John',
    email: 'john@test.com',
    password: 'pass123',
    role: 'USER'
  };
  
  service.createUser(userRequest).subscribe(user => {
    expect(user.name).toBe('John');
    expect(user.email).toBe('john@test.com');
  });
});
```

## 📞 Contact

If you have questions about contributing:

1. Review existing documentation
2. Search closed issues
3. Create a new issue with your question

## 📄 License

By contributing, you agree that your contributions will be licensed under the same license as the project.

---

Thank you for contributing to User Dashboard! 🚀
