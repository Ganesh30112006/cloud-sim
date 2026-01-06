# Cloud Simulator UI - Implementation Guide

## 🎯 Overview

This document provides a comprehensive guide to the Cloud Simulator Web UI implementation, including architecture decisions, code organization, and integration instructions.

---

## 📐 Architecture

### State Management Strategy

**Zustand** was chosen over Redux for several reasons:
- Minimal boilerplate
- No need for providers
- Built-in TypeScript support
- Middleware support (persistence)
- Simple and intuitive API

#### Store Structure

```typescript
src/store/
├── authStore.ts       # User authentication and session
├── themeStore.ts      # Dark/light mode preferences
└── simulatorStore.ts  # Test configs and results
```

Each store is independent and can be used in any component without prop drilling.

### Routing Architecture

**React Router v6** with nested routes and route protection:

```
/ (root)
├── /login (public)
└── / (protected)
    └── MainLayout
        ├── /dashboard
        ├── /configure
        └── /results
```

Protection is enforced at two levels:
1. Route level (`ProtectedRoute` component)
2. Component level (`Protected` wrapper with permissions)

### Component Architecture

**Atomic Design Pattern:**
- **Atoms:** Button, Input, Card (in `components/ui/`)
- **Molecules:** KPICard, Charts (in `components/charts/`)
- **Organisms:** Forms, Tables (embedded in pages)
- **Templates:** MainLayout (in `layouts/`)
- **Pages:** LoginPage, DashboardPage, etc. (in `pages/`)

---

## 🔐 RBAC Implementation

### Permission System

Permissions are string-based and mapped to roles:

```typescript
ROLE_PERMISSIONS = {
  Admin: ['view_dashboard', 'create_test', 'run_test', ...],
  Tester: ['view_dashboard', 'create_test', 'run_test', ...],
  Viewer: ['view_dashboard', 'view_results'],
}
```

### Usage Patterns

#### 1. Component-level Protection

```tsx
<Protected permission="create_test">
  <Button onClick={createTest}>Create Test</Button>
</Protected>
```

#### 2. Hook-based Checks

```tsx
const canRunTest = usePermission('run_test');

if (canRunTest) {
  // Show run button
}
```

#### 3. Route Protection

```tsx
<Route element={<ProtectedRoute />}>
  <Route path="/configure" element={<TestConfigPage />} />
</Route>
```

### Adding New Permissions

1. Add permission string to `ROLE_PERMISSIONS` in `constants.ts`
2. Assign to appropriate roles
3. Use `<Protected>` or `usePermission()` in components

---

## 🎨 Theming System

### Implementation

Dark/light mode is implemented using:
- Tailwind's `dark:` variants
- CSS custom properties in `index.css`
- Zustand store for persistence
- Class toggle on `<html>` element

### Color System

```css
/* Light mode */
--primary: 221.2 83.2% 53.3%
--background: 0 0% 100%

/* Dark mode (.dark class) */
--primary: 217.2 91.2% 59.8%
--background: 222.2 84% 4.9%
```

### Using Theme Colors

```tsx
// Tailwind classes automatically adjust
<div className="bg-background text-foreground">
  <p className="text-primary-600 dark:text-primary-400">
    Adapts to theme
  </p>
</div>
```

---

## 📊 Data Visualization

### Chart Library: Recharts

**Why Recharts:**
- React-first design
- Composable components
- Excellent TypeScript support
- Responsive out of the box
- Themeable

### Chart Components

#### Response Time Chart
```tsx
<ResponseTimeChart data={timeSeriesData} />
```
- Line chart showing response time trends
- Supports multiple series
- Custom tooltips

#### VM Load Chart
```tsx
<VMLoadChart data={vmLoadData} />
```
- Bar chart for resource distribution
- Color-coded by load level
- Multiple metrics (load, CPU, memory)

### Chart Theming

Charts automatically adapt to dark/light mode through Tailwind classes on axes and grids.

---

## 🔌 Backend Integration

### Current State: Mock Services

The application currently uses mock data for demonstration. All API logic is contained in:
- `src/services/authService.ts`
- `src/services/simulatorService.ts`

### Integration Steps

#### 1. Configure API Endpoint

Update `.env`:
```env
VITE_API_URL=http://localhost:8080/api
```

#### 2. Update AuthService

In `src/services/authService.ts`:

**Remove:**
```typescript
// Mock authentication logic (REMOVE IN PRODUCTION)
const mockUser = MOCK_USERS.find(...);
```

**Uncomment:**
```typescript
// PRODUCTION CODE:
const response = await this.api.post<LoginResponse>('/auth/login', credentials);
return response.data;
```

#### 3. Update SimulatorService

In `src/services/simulatorService.ts`:

**Remove:**
```typescript
// Mock simulation (REMOVE IN PRODUCTION)
await sleep(2000);
```

**Uncomment:**
```typescript
// PRODUCTION CODE:
const response = await this.api.post<SimulationResult>('/simulation/run', config);
return response.data;
```

#### 4. Remove Mock Data

Delete from `constants.ts`:
```typescript
export const MOCK_USERS = [...]; // REMOVE IN PRODUCTION
```

### Expected API Contract

#### Authentication

**POST /api/auth/login**
```json
Request:
{
  "username": "string",
  "password": "string"
}

Response:
{
  "user": {
    "id": "string",
    "username": "string",
    "email": "string",
    "role": "Admin" | "Tester" | "Viewer",
    "fullName": "string",
    "avatar": "string?",
    "createdAt": "ISO8601"
  },
  "token": "string (JWT)"
}
```

#### Run Simulation

**POST /api/simulation/run**
```json
Request:
{
  "name": "string",
  "testType": "Load" | "Stress" | "Spike",
  "requestsPerSecond": number,
  "duration": number,
  "stepIncrement": number?,
  "vmCount": number,
  "schedulingPolicy": "Round Robin" | "First Fit" | "Best Fit" | "Least Loaded"
}

Response:
{
  "id": "string",
  "configurationName": "string",
  "testType": "Load" | "Stress" | "Spike",
  "startTime": "ISO8601",
  "endTime": "ISO8601",
  "duration": number,
  "metrics": {
    "avgResponseTime": number,
    "throughput": number,
    "totalRequests": number,
    "vmUtilization": number,
    "successRate": number,
    "errorRate": number
  },
  "timeSeriesData": [
    {
      "timestamp": number,
      "responseTime": number,
      "throughput": number,
      "activeRequests": number
    }
  ],
  "vmLoadData": [
    {
      "vmId": "string",
      "load": number,
      "requests": number,
      "cpuUsage": number,
      "memoryUsage": number
    }
  ],
  "status": "Completed" | "Running" | "Failed",
  "createdBy": "string"
}
```

### CORS Configuration

Your Java backend must allow CORS from the frontend origin:

```java
@Configuration
public class CorsConfig {
    @Bean
    public WebMvcConfigurer corsConfigurer() {
        return new WebMvcConfigurer() {
            @Override
            public void addCorsMappings(CorsRegistry registry) {
                registry.addMapping("/api/**")
                    .allowedOrigins("http://localhost:5173")
                    .allowedMethods("GET", "POST", "PUT", "DELETE")
                    .allowedHeaders("*")
                    .allowCredentials(true);
            }
        };
    }
}
```

---

## 🧪 Testing Different Roles

### Admin Role
Login: `admin / admin123`

**Can:**
- ✅ View dashboard
- ✅ Create and configure tests
- ✅ Run simulations
- ✅ View all results
- ✅ Export data
- ✅ Delete results
- ✅ Manage users (UI ready, backend needed)

### Tester Role
Login: `tester / tester123`

**Can:**
- ✅ View dashboard
- ✅ Create and configure tests
- ✅ Run simulations
- ✅ View results
- ✅ Export data

**Cannot:**
- ❌ Manage users
- ❌ Delete results
- ❌ System configuration

### Viewer Role
Login: `viewer / viewer123`

**Can:**
- ✅ View dashboard
- ✅ View results

**Cannot:**
- ❌ Create tests
- ❌ Run simulations
- ❌ Export data
- ❌ Modify anything

---

## 🎯 Key Files Explained

### `src/types/index.ts`
Central TypeScript type definitions. All interfaces used across the application.

**Important Types:**
- `UserRole`: Role enumeration
- `TestConfiguration`: Test setup parameters
- `SimulationResult`: Complete result structure
- `KPICard`: Dashboard metric display

### `src/utils/constants.ts`
Application-wide constants and configuration.

**Key Exports:**
- `API_CONFIG`: Backend URL and timeout
- `ROLE_PERMISSIONS`: RBAC permission mapping
- `TEST_PRESETS`: Pre-configured test templates
- `VALIDATION_RULES`: Input validation limits
- `CHART_COLORS`: Visualization color scheme

### `src/utils/helpers.ts`
Utility functions used throughout the app.

**Important Functions:**
- `cn()`: Tailwind class merger
- `formatNumber()`: Number formatting
- `formatDate()`: Date formatting
- `downloadJSON()`: Export functionality
- `downloadCSV()`: CSV export

### `src/store/authStore.ts`
Authentication state management.

**State:**
- `user`: Current user object
- `token`: JWT authentication token
- `isAuthenticated`: Boolean flag

**Actions:**
- `login()`: Authenticate user
- `logout()`: Clear session
- `checkAuth()`: Verify authentication

### `src/services/authService.ts`
Authentication API service.

**Methods:**
- `login()`: User login
- `logout()`: User logout
- `verifyToken()`: Token validation
- `getCurrentUser()`: Fetch user profile

---

## 🚀 Performance Optimizations

### Code Splitting
React Router automatically splits routes into separate chunks.

### Lazy Loading
Use React.lazy() for heavy components:

```tsx
const HeavyChart = React.lazy(() => import('./HeavyChart'));

<Suspense fallback={<Spinner />}>
  <HeavyChart />
</Suspense>
```

### Memoization
Use React.memo() for expensive renders:

```tsx
export const KPICard = React.memo<KPICardProps>(({ kpi }) => {
  // Component logic
});
```

### Zustand Selectors
Optimize re-renders with specific selectors:

```tsx
// ❌ Bad - rerenders on any auth state change
const authStore = useAuthStore();

// ✅ Good - only rerenders when user changes
const user = useAuthStore(state => state.user);
```

---

## 🎨 Styling Best Practices

### Tailwind Utilities
Use Tailwind's utility classes for consistency:

```tsx
// ✅ Good
<div className="px-4 py-2 rounded-lg bg-primary-500">

// ❌ Avoid
<div style={{ padding: '8px 16px', borderRadius: '8px' }}>
```

### Dark Mode
Always provide dark mode variants:

```tsx
<div className="bg-white dark:bg-gray-800 text-gray-900 dark:text-white">
```

### Responsive Design
Use Tailwind's responsive prefixes:

```tsx
<div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-6">
```

---

## 🔧 Extending the Application

### Adding a New Page

1. **Create page component:**
```tsx
// src/pages/NewPage.tsx
export const NewPage: React.FC = () => {
  return (
    <div>
      <h1>New Page</h1>
    </div>
  );
};
```

2. **Add route:**
```tsx
// src/routes/index.tsx
{
  path: 'new-page',
  element: <NewPage />,
}
```

3. **Add navigation link:**
```tsx
// src/layouts/MainLayout.tsx
{
  path: '/new-page',
  label: 'New Page',
  icon: NewIcon,
  permission: 'view_new_page',
}
```

### Adding a New Permission

1. **Define permission in constants:**
```tsx
export const ROLE_PERMISSIONS = {
  Admin: [..., 'new_permission'],
  Tester: [..., 'new_permission'],
  Viewer: [...],
};
```

2. **Use in component:**
```tsx
<Protected permission="new_permission">
  <Button>Protected Action</Button>
</Protected>
```

### Adding a New Chart Type

1. **Create chart component:**
```tsx
// src/components/charts/NewChart.tsx
export const NewChart: React.FC<Props> = ({ data }) => {
  return (
    <Card>
      <ResponsiveContainer width="100%" height={300}>
        <LineChart data={data}>
          {/* Chart configuration */}
        </LineChart>
      </ResponsiveContainer>
    </Card>
  );
};
```

2. **Use in page:**
```tsx
<NewChart data={simulationData} />
```

---

## 📦 Build and Deployment

### Development Build
```bash
npm run dev
```
Starts Vite dev server with HMR at `http://localhost:5173`

### Production Build
```bash
npm run build
```
Creates optimized build in `dist/` folder

### Preview Production Build
```bash
npm run preview
```
Serves production build locally

### Deployment Options

#### Static Hosting (Netlify, Vercel)
```bash
npm run build
# Deploy dist/ folder
```

#### Docker
```dockerfile
FROM node:18-alpine
WORKDIR /app
COPY package*.json ./
RUN npm install
COPY . .
RUN npm run build
RUN npm install -g serve
CMD ["serve", "-s", "dist", "-l", "3000"]
```

#### Nginx
```nginx
server {
    listen 80;
    server_name your-domain.com;
    
    location / {
        root /usr/share/nginx/html;
        try_files $uri $uri/ /index.html;
    }
    
    location /api {
        proxy_pass http://backend:8080;
    }
}
```

---

## 🔍 Troubleshooting

### Common Issues

#### 1. Dark mode not persisting
**Solution:** Check localStorage in browser DevTools. Clear if corrupted.

#### 2. Charts not rendering
**Solution:** Ensure data format matches interface in `types/index.ts`

#### 3. Permission denied
**Solution:** Verify user role and permission mapping in `constants.ts`

#### 4. API calls failing
**Solution:** 
- Check CORS configuration on backend
- Verify API_URL in .env
- Check network tab in DevTools

#### 5. Theme not applying
**Solution:** Ensure `dark` class is on `<html>` element

---

## 📚 Additional Resources

### Documentation
- [React Router Docs](https://reactrouter.com/)
- [Tailwind CSS Docs](https://tailwindcss.com/)
- [Zustand Docs](https://github.com/pmndrs/zustand)
- [Recharts Docs](https://recharts.org/)
- [Framer Motion Docs](https://www.framer.com/motion/)

### Code Examples
All major patterns are demonstrated in the existing codebase. Key files to reference:
- Authentication: `LoginPage.tsx` + `authStore.ts`
- RBAC: `Protected.tsx` + `usePermissions.ts`
- Forms: `TestConfigPage.tsx`
- Charts: `components/charts/`
- Layout: `MainLayout.tsx`

---

## ✅ Checklist for Production

- [ ] Remove all mock data and functions
- [ ] Uncomment production API calls
- [ ] Update API_URL in .env
- [ ] Test all user roles
- [ ] Verify CORS configuration
- [ ] Implement proper error boundaries
- [ ] Add loading states for all async operations
- [ ] Test dark/light mode in all pages
- [ ] Verify responsive design on mobile
- [ ] Run `npm run build` successfully
- [ ] Test production build with `npm run preview`
- [ ] Set up proper JWT refresh mechanism
- [ ] Implement rate limiting protection
- [ ] Add analytics tracking (optional)
- [ ] Set up error monitoring (Sentry, etc.)
- [ ] Configure CDN for assets

---

**Happy Coding! 🚀**
