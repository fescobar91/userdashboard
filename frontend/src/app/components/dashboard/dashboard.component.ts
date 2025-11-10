import { Component, OnInit } from '@angular/core';
import { Router } from '@angular/router';
import { AuthService } from '../../services/auth.service';
import { UserService } from '../../services/user.service';
import { User } from '../../models/user.model';
import { RouterModule } from '@angular/router';
import { LayoutComponent } from '../layout/layout.component';

import { CommonModule } from '@angular/common';

@Component({
  selector: 'app-dashboard',
  templateUrl: './dashboard.component.html',
  styleUrls: ['./dashboard.component.css'],
  standalone: true,
  imports: [CommonModule, RouterModule, LayoutComponent]
})

export class DashboardComponent implements OnInit {
  currentUser: User | null = null;
  adminTestResult: string = '';

  constructor(
    private authService: AuthService,
    private userService: UserService,
    private router: Router
  ) {}

  ngOnInit(): void {
    this.authService.currentUser$.subscribe(user => {
      this.currentUser = user;
    });
  }

  get isAdmin(): boolean {
    return this.authService.isAdmin();
  }

  logout(): void {
    this.authService.logout();
    this.router.navigate(['/login']);
  }

  testAdminEndpoint(): void {
    this.userService.testAdminEndpoint().subscribe({
      next: (result) => {
        this.adminTestResult = result;
      },
      error: (err) => {
        this.adminTestResult = 'Access denied or error occurred';
        console.error('Admin test error:', err);
      }
    });
  }
}