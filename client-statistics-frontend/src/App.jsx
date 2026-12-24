import { useState } from 'react'
import NavBar from './components/NavBar.jsx'
import ClientStatisticsPage from './pages/ClientStatisticsPage.jsx'
import LoyalCustomersPage from './pages/LoyalCustomersPage.jsx'

// Root component: remembers which page is open and displays it
export default function App() {
  const [page, setPage] = useState('statistics')

  return (
    <>
      <NavBar page={page} onChangePage={setPage} />
      <main>
        {page === 'statistics' ? <ClientStatisticsPage /> : <LoyalCustomersPage />}
      </main>
    </>
  )
}
