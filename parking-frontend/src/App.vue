<template>
  <div class="app">
    <nav class="nav">
      <div class="nav__container">
        <div class="nav__brand">Автостоянка</div>
        <div class="nav__links">
          <router-link to="/" class="nav__link" active-class="active"> Учёт </router-link>
          <router-link to="/booking" class="nav__link" active-class="active">
            Бронирование
          </router-link>
        </div>
      </div>
    </nav>

    <main class="main">
      <router-view />
    </main>
  </div>
</template>

<style>
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

body {
  font-family:
    -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, 'Helvetica Neue', Arial, sans-serif;
  background: #f3f4f6;
  color: #1f2937;
}

.app {
  min-height: 100vh;
}

.nav {
  background: white;
  border-bottom: 1px solid #e5e7eb;
  position: sticky;
  top: 0;
  z-index: 100;
}

.nav__container {
  max-width: 1280px;
  margin: 0 auto;
  padding: 0 1.5rem;
  display: flex;
  justify-content: space-between;
  align-items: center;
  height: 64px;
}

.nav__brand {
  font-size: 1.25rem;
  font-weight: 600;
  color: #3b82f6;
}

.nav__links {
  display: flex;
  gap: 1rem;
}

.nav__link {
  padding: 0.5rem 1rem;
  text-decoration: none;
  color: #6b7280;
  border-radius: 6px;
  transition: all 0.2s;
}

.nav__link:hover {
  background: #f3f4f6;
  color: #374151;
}

.nav__link.active {
  background: #dbeafe;
  color: #3b82f6;
}

.main {
  max-width: 1280px;
  margin: 0 auto;
}
</style>
