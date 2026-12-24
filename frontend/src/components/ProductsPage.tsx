import { useCallback, useEffect, useState } from 'react';
import type { FormEvent } from 'react';
import { LogOut, Pencil, Plus, RotateCcw, Search, Trash2 } from 'lucide-react';
import { useAuth } from '../context/AuthContext';
import { extractError, productService } from '../lib/api';
import type { Product, ProductFilters } from '../types';
import { Banner } from './FormControls';
import ProductFormModal from './ProductFormModal';

const priceFormatter = new Intl.NumberFormat('en-US', { style: 'currency', currency: 'USD' });
const dateFormatter = new Intl.DateTimeFormat('en-GB', { dateStyle: 'medium', timeStyle: 'short' });
const initialFilters: ProductFilters = { name: '', minPrice: '', maxPrice: '' };

export default function ProductsPage() {
  const { user, logout } = useAuth();
  const [items, setItems] = useState<Product[]>([]);
  const [filters, setFilters] = useState<ProductFilters>(initialFilters);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [toast, setToast] = useState('');
  const [modalProduct, setModalProduct] = useState<Product | null | undefined>(undefined);
  const [pendingDelete, setPendingDelete] = useState<Product | null>(null);

  const fetchProducts = useCallback(async (active: ProductFilters) => {
    setLoading(true);
    setError('');
    try {
      const response = await productService.list(active);
      setItems(response.items);
    } catch (err) {
      setError(extractError(err).message);
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    void fetchProducts(initialFilters);
  }, [fetchProducts]);

  useEffect(() => {
    if (!toast) return;
    const timer = setTimeout(() => setToast(''), 3000);
    return () => clearTimeout(timer);
  }, [toast]);

  const onSearchSubmit = (e: FormEvent) => {
    e.preventDefault();
    if (filters.minPrice && filters.maxPrice && Number(filters.minPrice) > Number(filters.maxPrice)) {
      setError('Min price must be less than or equal to max price');
      return;
    }
    void fetchProducts(filters);
  };

  const onResetFilters = () => {
    setFilters(initialFilters);
    void fetchProducts(initialFilters);
  };

  const onProductSaved = (product: Product, created: boolean) => {
    setModalProduct(undefined);
    setToast(created ? `Created "${product.name}"` : `Updated "${product.name}"`);
    void fetchProducts(filters);
  };

  const onConfirmDelete = async () => {
    if (!pendingDelete) return;
    try {
      await productService.remove(pendingDelete.id);
      setToast(`Deleted "${pendingDelete.name}"`);
      void fetchProducts(filters);
    } catch (err) {
      setError(extractError(err).message);
    } finally {
      setPendingDelete(null);
    }
  };

  const closeModal = useCallback(() => setModalProduct(undefined), []);

  return (
    <div className="min-h-screen bg-slate-50">
      <header className="border-b border-slate-200 bg-white">
        <div className="mx-auto flex max-w-6xl items-center justify-between px-4 py-4">
          <div>
            <h1 className="text-lg font-bold text-slate-900">Product Catalog</h1>
            <p className="text-xs text-slate-500">Logged in as {user?.username}</p>
          </div>
          <button
            type="button"
            onClick={logout}
            className="inline-flex items-center gap-2 rounded-lg border border-slate-300 px-3 py-2 text-sm font-medium text-slate-700 hover:bg-slate-50"
          >
            <LogOut className="h-4 w-4" /> Logout
          </button>
        </div>
      </header>

      <main className="mx-auto max-w-6xl space-y-4 px-4 py-6">
        <form
          onSubmit={onSearchSubmit}
          className="grid gap-3 rounded-2xl border border-slate-200 bg-white p-4 shadow-xs md:grid-cols-[2fr_1fr_1fr_auto]"
        >
          <div className="relative">
            <Search className="pointer-events-none absolute left-3 top-2.5 h-4 w-4 text-slate-400" />
            <input
              placeholder="Search by product name…"
              value={filters.name}
              onChange={(e) => setFilters((f) => ({ ...f, name: e.target.value }))}
              className="w-full rounded-lg border border-slate-300 py-2 pl-9 pr-3 text-sm outline-none focus:border-indigo-500 focus:ring-2 focus:ring-indigo-100"
            />
          </div>
          <input
            type="number"
            min="0"
            step="0.01"
            placeholder="Min price"
            value={filters.minPrice}
            onChange={(e) => setFilters((f) => ({ ...f, minPrice: e.target.value }))}
            className="rounded-lg border border-slate-300 px-3 py-2 text-sm outline-none focus:border-indigo-500 focus:ring-2 focus:ring-indigo-100"
          />
          <input
            type="number"
            min="0"
            step="0.01"
            placeholder="Max price"
            value={filters.maxPrice}
            onChange={(e) => setFilters((f) => ({ ...f, maxPrice: e.target.value }))}
            className="rounded-lg border border-slate-300 px-3 py-2 text-sm outline-none focus:border-indigo-500 focus:ring-2 focus:ring-indigo-100"
          />
          <div className="flex gap-2">
            <button
              type="submit"
              className="rounded-lg bg-slate-900 px-4 py-2 text-sm font-semibold text-white hover:bg-slate-800"
            >
              Filter
            </button>
            <button
              type="button"
              onClick={onResetFilters}
              title="Reset filters"
              className="rounded-lg border border-slate-300 px-3 py-2 text-slate-600 hover:bg-slate-50"
            >
              <RotateCcw className="h-4 w-4" />
            </button>
          </div>
        </form>

        {error && <Banner message={error} />}
        {toast && <Banner message={toast} variant="success" />}

        <section className="overflow-hidden rounded-2xl border border-slate-200 bg-white shadow-xs">
          <div className="flex items-center justify-between border-b border-slate-100 px-4 py-3">
            <h2 className="text-sm font-semibold text-slate-700">
              Products <span className="ml-1 rounded-full bg-slate-100 px-2 py-0.5 text-xs">{items.length}</span>
            </h2>
            <button
              type="button"
              onClick={() => setModalProduct(null)}
              className="inline-flex items-center gap-1.5 rounded-lg bg-indigo-600 px-3 py-2 text-sm font-semibold text-white hover:bg-indigo-700"
            >
              <Plus className="h-4 w-4" /> Add Product
            </button>
          </div>

          <div className="overflow-x-auto">
            <table className="min-w-full divide-y divide-slate-100 text-sm">
              <thead className="bg-slate-50 text-left text-xs font-semibold uppercase tracking-wide text-slate-500">
                <tr>
                  <th className="px-4 py-3">Name</th>
                  <th className="px-4 py-3">Description</th>
                  <th className="px-4 py-3 text-right">Price</th>
                  <th className="px-4 py-3">Created</th>
                  <th className="px-4 py-3 text-right">Actions</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-100">
                {loading ? (
                  <tr>
                    <td colSpan={5} className="px-4 py-10 text-center text-slate-400">Loading products…</td>
                  </tr>
                ) : items.length === 0 ? (
                  <tr>
                    <td colSpan={5} className="px-4 py-10 text-center text-slate-400">No products found.</td>
                  </tr>
                ) : (
                  items.map((item) => (
                    <tr key={item.id} className="hover:bg-slate-50/70">
                      <td className="px-4 py-3 font-medium text-slate-900">{item.name}</td>
                      <td className="max-w-md truncate px-4 py-3 text-slate-600" title={item.description ?? ''}>
                        {item.description || <span className="text-slate-300">—</span>}
                      </td>
                      <td className="px-4 py-3 text-right font-mono text-slate-900">
                        {priceFormatter.format(item.price)}
                      </td>
                      <td className="whitespace-nowrap px-4 py-3 text-slate-500">
                        {dateFormatter.format(new Date(item.createdAt))}
                      </td>
                      <td className="px-4 py-3">
                        <div className="flex justify-end gap-1">
                          <button
                            type="button"
                            onClick={() => setModalProduct(item)}
                            className="rounded-md p-2 text-slate-500 hover:bg-indigo-50 hover:text-indigo-600"
                            title="Edit product"
                          >
                            <Pencil className="h-4 w-4" />
                          </button>
                          <button
                            type="button"
                            onClick={() => setPendingDelete(item)}
                            className="rounded-md p-2 text-slate-500 hover:bg-rose-50 hover:text-rose-600"
                            title="Delete product"
                          >
                            <Trash2 className="h-4 w-4" />
                          </button>
                        </div>
                      </td>
                    </tr>
                  ))
                )}
              </tbody>
            </table>
          </div>
        </section>
      </main>

      {modalProduct !== undefined && (
        <ProductFormModal product={modalProduct} onClose={closeModal} onSaved={onProductSaved} />
      )}

      {pendingDelete && (
        <div
          className="fixed inset-0 z-50 flex items-center justify-center bg-slate-900/40 p-4 backdrop-blur-xs"
          onClick={() => setPendingDelete(null)}
        >
          <div
            role="alertdialog"
            className="w-full max-w-sm rounded-2xl bg-white p-6 shadow-xl"
            onClick={(e) => e.stopPropagation()}
          >
            <h3 className="text-lg font-semibold text-slate-900">Delete product?</h3>
            <p className="mt-2 text-sm text-slate-600">
              "<span className="font-medium">{pendingDelete.name}</span>" will be removed permanently.
            </p>
            <div className="mt-6 flex justify-end gap-2">
              <button
                type="button"
                onClick={() => setPendingDelete(null)}
                className="rounded-lg border border-slate-300 px-4 py-2 text-sm font-medium text-slate-700 hover:bg-slate-50"
              >
                Cancel
              </button>
              <button
                type="button"
                onClick={onConfirmDelete}
                className="rounded-lg bg-rose-600 px-4 py-2 text-sm font-semibold text-white hover:bg-rose-700"
              >
                Delete
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}
