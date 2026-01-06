# ⚡ Quick Start Guide

## 🚀 Run the Application (2 minutes)

### Step 1: Navigate to Project
```bash
cd "c:\Users\chowd\OneDrive\Desktop\cloud simulator\cloud-simulator-ui"
```

### Step 2: Install Dependencies (if not done)
```bash
npm install
```

### Step 3: Start Development Server
```bash
npm run dev
```

### Step 4: Open Browser
Visit: **http://localhost:5173**

### Step 5: Login
Try these credentials:

**Admin Access:**
- Username: `admin`
- Password: `admin123`

**Tester Access:**
- Username: `tester`
- Password: `tester123`

**Viewer Access:**
- Username: `viewer`
- Password: `viewer123`

## 🎯 Quick Feature Tour

### 1. Dashboard (All Roles)
- View KPI cards with animated metrics
- See response time charts
- Check VM load distribution
- Review recent simulation history

### 2. Configure Test (Admin & Tester Only)
- Click "Configure Test" in sidebar
- Choose a preset or create custom config
- Select test type: Load, Stress, or Spike
- Set requests/sec, duration, VM count
- Choose scheduling policy
- Click "Run Simulation"

### 3. View Results (All Roles)
- Navigate to "Results" page
- See comprehensive metrics table
- Explore interactive charts
- Export data as JSON or CSV (Admin & Tester only)

### 4. Toggle Dark/Light Mode
- Click the moon/sun icon in top right
- Theme persists across sessions

### 5. Test RBAC
- Logout and login as different roles
- Notice how UI elements appear/disappear
- Try to access restricted features

## 🔧 Common Commands

```bash
# Start development server
npm run dev

# Build for production
npm run build

# Preview production build
npm run preview

# Clear cache and restart
Remove-Item -Recurse -Force node_modules\.vite
npm run dev
```

## 📋 What to Check

- [ ] Login page loads with glassmorphism effect
- [ ] All three roles have different access levels
- [ ] Dashboard shows animated KPI cards
- [ ] Charts render properly
- [ ] Dark mode toggle works
- [ ] Test configuration form validates input
- [ ] Simulation runs and shows results
- [ ] Export buttons work for authorized roles
- [ ] Sidebar navigation is responsive
- [ ] Mobile menu works on smaller screens

## 🔌 Backend Integration Checklist

When ready to connect to your Java backend:

1. [ ] Update `.env` with backend URL
2. [ ] Configure CORS on Java backend
3. [ ] Update `src/services/authService.ts` (remove mock code)
4. [ ] Update `src/services/simulatorService.ts` (remove mock code)
5. [ ] Test login endpoint
6. [ ] Test simulation execution
7. [ ] Verify results display

## 📚 Documentation

- **PROJECT_SUMMARY.md** - Complete project overview
- **IMPLEMENTATION_GUIDE.md** - Technical details and API contracts
- **README.md** - Full documentation

## 🎨 Customize

Want to change colors?
Edit `tailwind.config.js`:
```javascript
colors: {
  primary: {
    500: '#your-color', // Main brand color
  },
}
```

Want to add a new test preset?
Edit `src/utils/constants.ts`:
```typescript
export const TEST_PRESETS = [
  // Add your preset here
];
```

## ❓ Troubleshooting

**Port already in use?**
```bash
# Use different port
npm run dev -- --port 5174
```

**Dark mode not working?**
- Check browser console for errors
- Clear localStorage
- Refresh page

**Charts not showing?**
- Ensure data format matches types
- Check browser console
- Verify Recharts is installed

**Permission denied?**
- Check user role
- Verify ROLE_PERMISSIONS in constants.ts
- Ensure Protected component is used correctly

## 🎉 You're Ready!

The application is fully functional and ready to use. Explore all features, test different roles, and when ready, integrate with your Java backend!

**Happy Testing! 🚀**
