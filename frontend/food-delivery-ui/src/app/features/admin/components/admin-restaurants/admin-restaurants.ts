
import { Component, inject, TemplateRef, ViewChild } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatDialog, MatDialogModule } from '@angular/material/dialog';

import {
  AdminRestaurantCreateRequest,
  AdminRestaurantCreateResponse
} from '../../models/admin-restaurant.model';

import { RestaurantService } from '../../../../core/services/restaurant/restaurant';

@Component({
  selector: 'app-admin-restaurants',
  imports: [ReactiveFormsModule, MatDialogModule],
  templateUrl: './admin-restaurants.html',
  styleUrl: './admin-restaurants.scss',
})
export class AdminRestaurants {
  private readonly formBuilder = inject(FormBuilder);
  private readonly restaurantService = inject(RestaurantService);
  private readonly dialog = inject(MatDialog);

  /** References the restaurant creation dialog template. */
  @ViewChild('createRestaurantDialog')
  createRestaurantDialog!: TemplateRef<unknown>;

  /** Tracks the API submission state. */
  isSubmitting = false;

  /** Stores an error message returned by the API. */
  errorMessage = '';

  /** Stores the successful creation response. */
  createdRestaurant: AdminRestaurantCreateResponse | null = null;

  /** Form containing restaurant and restaurant-owner details. */
  restaurantForm = this.formBuilder.group({
    name: ['', [Validators.required, Validators.maxLength(100)]],
    description: ['', [Validators.required, Validators.maxLength(500)]],
    address: ['', [Validators.required, Validators.maxLength(255)]],
    imageUrl: ['', [Validators.required]],
    imageAlt: ['', [Validators.required, Validators.maxLength(150)]],
    cuisine: ['', [Validators.required]],
    rating: [null as number | null, [Validators.min(0), Validators.max(5)]],
    deliveryTime: ['', [Validators.required]],
    distance: ['', [Validators.required]],
    priceForOne: [null as number | null, [Validators.min(0)]],
    badge: [''],
    discount: [''],
    ownerFirstName: ['', [Validators.required, Validators.maxLength(50)]],
    ownerLastName: ['', [Validators.required, Validators.maxLength(50)]],
    ownerEmail: ['', [Validators.required, Validators.email, Validators.maxLength(254)]],
  });

  /** Opens the restaurant creation form as a Material dialog. */
  openCreateForm(): void {
    this.errorMessage = '';
    this.createdRestaurant = null;

    this.dialog.open(this.createRestaurantDialog, {
      width: '850px',
      maxWidth: '95vw',
      maxHeight: '90vh',
      autoFocus: false,
      restoreFocus: true,
      disableClose: true,
      panelClass: 'restaurant-dialog-panel',
    });
  }

  /** Closes the restaurant creation dialog and resets the form. */
  closeCreateForm(): void {
    if (this.isSubmitting) {
      return;
    }

    this.dialog.closeAll();
    this.restaurantForm.reset();
    this.errorMessage = '';
  }

  /** Submits restaurant and owner details to the backend API. */
  createRestaurant(): void {
    if (this.restaurantForm.invalid) {
      this.restaurantForm.markAllAsTouched();
      return;
    }

    const request = this.restaurantForm.getRawValue() as AdminRestaurantCreateRequest;

    this.isSubmitting = true;
    this.errorMessage = '';
    this.createdRestaurant = null;

    this.restaurantService.createRestaurant(request).subscribe({
      next: (response) => {
        this.createdRestaurant = response;
        this.isSubmitting = false;
        this.restaurantForm.reset();
        this.dialog.closeAll();
      },
      error: (error) => {
        this.errorMessage =
          error?.error?.message ||
          error?.error?.error ||
          'Unable to create the restaurant. Please try again.';

        this.isSubmitting = false;
      },
    });
  }

  /** Returns whether a form field should display its validation error. */
  showError(controlName: string): boolean {
    const control = this.restaurantForm.get(controlName);
    return !!control && control.invalid && (control.dirty || control.touched);
  }

  /** Copies the generated temporary password when the browser permits it. */
  copyTemporaryPassword(): void {
    const password = this.createdRestaurant?.temporaryPassword;

    if (password && typeof navigator !== 'undefined' && navigator.clipboard) {
      navigator.clipboard.writeText(password);
    }
  }
}
