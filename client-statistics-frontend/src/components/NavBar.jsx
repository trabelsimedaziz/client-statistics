// Navigation bar: one button per page
export default function NavBar({ page, onChangePage }) {
  return (
    <nav>
      <button
        className={page === 'statistics' ? 'active' : ''}
        onClick={() => onChangePage('statistics')}
      >
        Client statistics
      </button>
      <button
        className={page === 'loyal' ? 'active' : ''}
        onClick={() => onChangePage('loyal')}
      >
        Loyal customers
      </button>
    </nav>
  )
}
