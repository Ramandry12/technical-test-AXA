import { useState } from 'react';
import type { ChangeEvent, FormEvent } from 'react';
import { Package } from 'lucide-react';
import { useAuth } from '../context/AuthContext';
import { extractError } from '../lib/api';
import { Banner, InputField } from './FormControls';

type AuthMode = 'login' | 'register';

const PASSWORD_RULE = /^(?=.*[a-z])(?=.*[A-Z])(?=.*\d)(?=.*[^A-Za-z\d\s])\S{8,100}$/;

export default function AuthPage() {
  const { login, register } = useAuth();
  const [mode, setMode] = useState<AuthMode>('login');
  const [values, setValues] = useState({ username: '', email: '', usernameOrEmail: '', password: '' });
  const [fieldErrors, setFieldErrors] = useState<Record<string, string>>({});
  const [errorMessage, setErrorMessage] = useState('');
  const [busy, setBusy] = useState(false);

  const onChange = (field: keyof typeof values) => (e: ChangeEvent<HTMLInputElement>) => {
    setValues((prev) => ({ ...prev, [field]: e.target.value }));
  };

  const toggleMode = (next: AuthMode) => {
    setMode(next);
    setErrorMessage('');
    setFieldErrors({});
  };

  const onSubmit = async (e: FormEvent) => {
    e.preventDefault();
    setErrorMessage('');
    setFieldErrors({});

    if (mode === 'register' && !PASSWORD_RULE.test(values.password)) {
      setFieldErrors({
        password: 'Min. 8 chars with uppercase, lowercase, number, special character, and no spaces',
      });
      return;
    }

    setBusy(true);
    try {
      if (mode === 'login') {
        await login({ usernameOrEmail: values.usernameOrEmail, password: values.password });
      } else {
        await register({ username: values.username, email: values.email, password: values.password });
      }
    } catch (err) {
      const parsed = extractError(err);
      setErrorMessage(parsed.message);
      setFieldErrors(parsed.fieldErrors);
    } finally {
      setBusy(false);
    }
  };

  return (
    <div className="flex min-h-screen items-center justify-center bg-slate-50 px-4 py-10">
      <div className="w-full max-w-md space-y-6">
        <div className="text-center">
          <div className="mx-auto mb-3 flex h-12 w-12 items-center justify-center rounded-xl bg-indigo-600 text-white shadow">
            <Package className="h-6 w-6" />
          </div>
          <h1 className="text-2xl font-bold text-slate-900">Product Catalog</h1>
          <p className="mt-1 text-sm text-slate-500">Sign in or register to manage products</p>
        </div>

        <div className="rounded-2xl border border-slate-200 bg-white p-6 shadow-sm">
          <div className="mb-5 grid grid-cols-2 rounded-lg bg-slate-100 p-1 text-sm font-medium">
            <button
              type="button"
              onClick={() => toggleMode('login')}
              className={`rounded-md py-2 transition ${mode === 'login' ? 'bg-white text-slate-900 shadow-xs' : 'text-slate-500'}`}
            >
              Sign in
            </button>
            <button
              type="button"
              onClick={() => toggleMode('register')}
              className={`rounded-md py-2 transition ${mode === 'register' ? 'bg-white text-slate-900 shadow-xs' : 'text-slate-500'}`}
            >
              Register
            </button>
          </div>

          <form onSubmit={onSubmit} className="space-y-4" noValidate>
            {errorMessage && <Banner message={errorMessage} />}

            {mode === 'login' ? (
              <InputField
                label="Username or email"
                name="usernameOrEmail"
                value={values.usernameOrEmail}
                onChange={onChange('usernameOrEmail')}
                error={fieldErrors.usernameOrEmail}
                autoComplete="username"
              />
            ) : (
              <>
                <InputField
                  label="Username"
                  name="username"
                  value={values.username}
                  onChange={onChange('username')}
                  error={fieldErrors.username}
                  autoComplete="username"
                />
                <InputField
                  label="Email"
                  name="email"
                  type="email"
                  value={values.email}
                  onChange={onChange('email')}
                  error={fieldErrors.email}
                  autoComplete="email"
                />
              </>
            )}

            <InputField
              label="Password"
              name="password"
              type="password"
              value={values.password}
              onChange={onChange('password')}
              error={fieldErrors.password}
              autoComplete={mode === 'login' ? 'current-password' : 'new-password'}
            />
            {mode === 'register' && (
              <p className="text-xs text-slate-500">
                Use 8–100 characters with uppercase, lowercase, number, special character, and no spaces.
              </p>
            )}

            <button
              type="submit"
              disabled={busy}
              className="w-full rounded-lg bg-indigo-600 py-2.5 text-sm font-semibold text-white transition hover:bg-indigo-700 disabled:opacity-60"
            >
              {busy ? 'Submitting…' : mode === 'login' ? 'Sign in' : 'Create account'}
            </button>
          </form>
        </div>
      </div>
    </div>
  );
}
