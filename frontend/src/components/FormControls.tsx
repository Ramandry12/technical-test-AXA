import type { InputHTMLAttributes, TextareaHTMLAttributes } from 'react';

interface ControlMeta {
  label: string;
  error?: string;
}

const fieldBase =
  'w-full rounded-lg border bg-white px-3 py-2 text-sm text-slate-900 shadow-xs outline-none transition placeholder:text-slate-400 focus:ring-2';

function borderTone(error?: string) {
  return error
    ? 'border-rose-400 focus:border-rose-500 focus:ring-rose-100'
    : 'border-slate-300 focus:border-indigo-500 focus:ring-indigo-100';
}

export function InputField({ label, error, id, ...props }: ControlMeta & InputHTMLAttributes<HTMLInputElement>) {
  const inputId = id ?? props.name;
  return (
    <div className="space-y-1">
      <label htmlFor={inputId} className="block text-sm font-medium text-slate-700">
        {label}
      </label>
      <input id={inputId} className={`${fieldBase} ${borderTone(error)}`} {...props} />
      {error && <p className="text-xs text-rose-600">{error}</p>}
    </div>
  );
}

export function TextAreaField({ label, error, id, ...props }: ControlMeta & TextareaHTMLAttributes<HTMLTextAreaElement>) {
  const inputId = id ?? props.name;
  return (
    <div className="space-y-1">
      <label htmlFor={inputId} className="block text-sm font-medium text-slate-700">
        {label}
      </label>
      <textarea id={inputId} className={`${fieldBase} ${borderTone(error)} resize-y`} {...props} />
      {error && <p className="text-xs text-rose-600">{error}</p>}
    </div>
  );
}

export function Banner({ message, variant = 'error' }: { message: string; variant?: 'error' | 'success' }) {
  const style =
    variant === 'error'
      ? 'border-rose-200 bg-rose-50 text-rose-700'
      : 'border-emerald-200 bg-emerald-50 text-emerald-700';
  return <div className={`rounded-lg border px-3 py-2 text-sm ${style}`}>{message}</div>;
}
