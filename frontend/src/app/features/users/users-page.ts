import { HttpErrorResponse } from '@angular/common/http';
import { Component, computed, inject, signal } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatCardModule } from '@angular/material/card';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { RouterLink } from '@angular/router';
import { HikerApiService, HikerView, MembershipStatus } from '../../api/hiker-api.service';

type StatusFilter = 'ALL' | MembershipStatus;
type RoleFilter = 'ALL' | 'HIKER' | 'ORGANIZER';

interface UsersFilter {
  search: string;
  membershipStatus: StatusFilter;
  role: RoleFilter;
}

const DEFAULT_FILTERS: UsersFilter = {
  search: '',
  membershipStatus: 'ALL',
  role: 'ALL',
};

@Component({
  selector: 'app-users-page',
  imports: [
    MatButtonModule,
    MatCardModule,
    MatFormFieldModule,
    MatInputModule,
    MatSelectModule,
    ReactiveFormsModule,
    RouterLink,
  ],
  templateUrl: './users-page.html',
  styleUrl: './users-page.css',
})
export class UsersPage {
  private readonly api = inject(HikerApiService);
  private readonly fb = inject(NonNullableFormBuilder);

  readonly users = signal<HikerView[]>([]);
  readonly loading = signal(true);
  readonly errorMessage = signal('');

  readonly filterForm = this.fb.group({
    search: [DEFAULT_FILTERS.search],
    membershipStatus: [DEFAULT_FILTERS.membershipStatus as StatusFilter],
    role: [DEFAULT_FILTERS.role as RoleFilter],
  });

  private readonly activeFilters = signal<UsersFilter>(DEFAULT_FILTERS);

  readonly filteredUsers = computed(() => {
    const filters = this.activeFilters();
    const query = filters.search.trim().toLowerCase();

    return this.users().filter((user) => {
      const fullName = `${user.firstName} ${user.lastName}`.toLowerCase();
      const matchesSearch =
        !query || fullName.includes(query) || user.email.toLowerCase().includes(query);
      const matchesStatus =
        filters.membershipStatus === 'ALL' || user.membershipStatus === filters.membershipStatus;
      const isOrganizer = user.organizerLevel !== null;
      const matchesRole =
        filters.role === 'ALL' ||
        (filters.role === 'ORGANIZER' && isOrganizer) ||
        (filters.role === 'HIKER' && !isOrganizer);

      return matchesSearch && matchesStatus && matchesRole;
    });
  });

  constructor() {
    this.loadUsers();
  }

  loadUsers(): void {
    this.loading.set(true);
    this.errorMessage.set('');

    this.api.listHikers().subscribe({
      next: (hikers) => {
        this.users.set(hikers);
        this.loading.set(false);
      },
      error: (error: unknown) => {
        this.errorMessage.set(loadErrorMessage(error));
        this.loading.set(false);
      },
    });
  }

  applyFilters(): void {
    this.activeFilters.set(this.filterForm.getRawValue());
  }

  resetFilters(): void {
    this.filterForm.reset(DEFAULT_FILTERS);
    this.activeFilters.set(DEFAULT_FILTERS);
  }

  protected formatLabel(value: string): string {
    return value
      .toLowerCase()
      .replaceAll('_', ' ')
      .replace(/\b\w/g, (letter) => letter.toUpperCase());
  }

  protected organizerDisplay(user: HikerView): string {
    return user.organizerLevel ? `Organizer · ${this.formatLabel(user.organizerLevel)}` : '—';
  }

  protected statusBadgeClass(status: MembershipStatus): string {
    return `status-badge status-badge--${status.toLowerCase()}`;
  }
}

function loadErrorMessage(error: unknown): string {
  if (error instanceof HttpErrorResponse) {
    if (error.status === 0) {
      return 'Could not reach the server. Check that the backend is running and try again.';
    }
    if (error.status === 403) {
      return 'Only administrators can view the users list.';
    }
  }
  return 'Unable to load users. Please try again.';
}
