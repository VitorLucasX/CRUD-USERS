import { Component, Inject, OnInit } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { MatDialogRef, MAT_DIALOG_DATA } from '@angular/material/dialog';
import { MatSnackBar } from '@angular/material/snack-bar';
import { User } from '../../models/user';
import { UserService } from '../../services/user.service';

@Component({
  selector: 'app-user-form-dialog',
  templateUrl: './user-form-dialog.component.html',
  styleUrls: ['./user-form-dialog.component.scss']
})
export class UserFormDialogComponent implements OnInit {
  userForm: FormGroup;
  isEditMode: boolean;
  isSaving = false;

  constructor(
    private fb: FormBuilder,
    private userService: UserService,
    private snackBar: MatSnackBar,
    public dialogRef: MatDialogRef<UserFormDialogComponent>,
    @Inject(MAT_DIALOG_DATA) public data: User | null
  ) {
    this.isEditMode = !!data;
    this.userForm = this.fb.group({
      name: [data?.name || '', [Validators.required, Validators.minLength(3)]],
      email: [data?.email || '', [Validators.required, Validators.email]],
      age: [data?.age || null, [Validators.required, Validators.min(18)]]
    });
  }

  ngOnInit(): void { }

  onCancel(): void {
    this.dialogRef.close();
  }

  onSave(): void {
    if (this.userForm.invalid) {
      return;
    }

    this.isSaving = true;
    const userData: User = this.userForm.value;

    const operation = this.isEditMode && this.data?.id
      ? this.userService.updateUser(this.data.id, userData)
      : this.userService.createUser(userData);

    operation.subscribe({
      next: () => {
        this.snackBar.open(`Usuário ${this.isEditMode ? 'atualizado' : 'criado'} com sucesso!`, 'Fechar', { duration: 3000 });
        this.dialogRef.close(true); // Fecha o dialog e sinaliza sucesso
      },
      error: (err) => {
        this.isSaving = false;
        const errorMessage = err.error?.message || `Erro ao salvar usuário.`;
        this.snackBar.open(errorMessage, 'Fechar', { duration: 5000 });
      }
    });
  }
}
