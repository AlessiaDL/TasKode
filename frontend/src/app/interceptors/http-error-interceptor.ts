import {inject} from '@angular/core';
import { catchError } from 'rxjs/operators';
import { ToastrService } from 'ngx-toastr';
import {HttpErrorResponse, HttpInterceptorFn
} from '@angular/common/http';
import {throwError} from 'rxjs';

export const httpErrorInterceptor: HttpInterceptorFn = (request, next) => {
  const toastr = inject(ToastrService);
  return next(request).pipe(
    catchError((error: HttpErrorResponse) => {
      if (error.status !== 401) { //401 token scaduto
        toastr.error(error.error?.message ?? 'OOPS! qualcosa è andato storto');
      }
      return throwError(() => error);
    })
  );
};
