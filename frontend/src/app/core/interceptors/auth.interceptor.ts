import { HttpInterceptorFn } from '@angular/common/http';
import { environment } from '../../../environment/environment';

export const authInterceptor: HttpInterceptorFn = (req, next) => {
  const apiReq = req.url.startsWith('http')
    ? req
    : req.clone({ url: `${environment.apiUrl}/${req.url}` });

  const token = localStorage.getItem('token');
  if (token) {
    const authReq = apiReq.clone({
      setHeaders: { Authorization: `Bearer ${token}` },
    });
    return next(authReq);
  }

  return next(apiReq);
};
