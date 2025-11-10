import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { UserService } from '../../services/user.service';
import { User, UserRequest } from '../../models/user.model';
import { LayoutComponent } from '../layout/layout.component';

@Component({
  selector: 'app-user-management',
  standalone: true,
  imports: [CommonModule, FormsModule, LayoutComponent],
  templateUrl: './user-management.component.html',
  styleUrls: ['./user-management.component.css']
})
export class UserManagementComponent implements OnInit {
  users: User[] = [];
  newUser: UserRequest = { name: '', email: '', password: '', role: 'USER' };
  editingUser: UserRequest = { name: '', email: '', password: '', role: 'USER' };
  editingUserId: number | null = null;
  loading = false;
  message = '';
  messageType = '';

  constructor(private userService: UserService) {}

  ngOnInit(): void {
    this.loadUsers();
  }

  loadUsers(): void {
    this.loading = true;
    this.userService.getAllUsers().subscribe({
      next: (users) => {
        this.users = users;
        this.loading = false;
      },
      error: (err) => {
        this.showMessage('Error loading users', 'error');
        this.loading = false;
        console.error('Error loading users:', err);
      }
    });
  }

  createUser(): void {
    this.userService.createUser(this.newUser).subscribe({
      next: () => {
        this.showMessage('User created successfully', 'success');
        this.newUser = { name: '', email: '', password: '', role: 'USER' };
        this.loadUsers();
      },
      error: (err) => {
        this.showMessage('Error creating user', 'error');
        console.error('Error creating user:', err);
      }
    });
  }

  startEdit(user: User): void {
    this.editingUserId = user.id!;
    this.editingUser = {
      name: user.name,
      email: user.email,
      password: '', // Don't prefill password
      role: user.role
    };
  }

  saveEdit(userId: number): void {
    this.userService.updateUser(userId, this.editingUser).subscribe({
      next: () => {
        this.showMessage('User updated successfully', 'success');
        this.cancelEdit();
        this.loadUsers();
      },
      error: (err) => {
        this.showMessage('Error updating user', 'error');
        console.error('Error updating user:', err);
      }
    });
  }

  cancelEdit(): void {
    this.editingUserId = null;
    this.editingUser = { name: '', email: '', password: '', role: 'USER' };
  }

  deleteUser(userId: number): void {
    if (confirm('Are you sure you want to delete this user?')) {
      this.userService.deleteUser(userId).subscribe({
        next: () => {
          this.showMessage('User deleted successfully', 'success');
          this.loadUsers();
        },
        error: (err) => {
          this.showMessage('Error deleting user', 'error');
          console.error('Error deleting user:', err);
        }
      });
    }
  }

  isEditing(userId: number): boolean {
    return this.editingUserId === userId;
  }

  private showMessage(message: string, type: string): void {
    this.message = message;
    this.messageType = type;
    setTimeout(() => {
      this.message = '';
      this.messageType = '';
    }, 3000);
  }
}