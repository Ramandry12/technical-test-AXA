import { AuthProvider, useAuth } from './context/AuthContext';
import AuthPage from './components/AuthPage';
import ProductsPage from './components/ProductsPage';

function RootView() {
  const { isAuthenticated } = useAuth();
  return isAuthenticated ? <ProductsPage /> : <AuthPage />;
}

export default function App() {
  return (
    <AuthProvider>
      <RootView />
    </AuthProvider>
  );
}
