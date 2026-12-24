// Most requested products: one bar per product
export default function TopProducts({ products }) {
  // The backend sorts the products, so the first one has the highest quantity
  const highestQuantity = products[0].quantity

  return (
    <section>
      <h2>Most requested products</h2>
      <ul className="bars">
        {products.map((product) => (
          <li key={product.productId}>
            <span>{product.designation}</span>
            <div className="bar-track">
              <div className="bar" style={{ width: `${(product.quantity / highestQuantity) * 100}%` }} />
            </div>
            <strong>{product.quantity}</strong>
          </li>
        ))}
      </ul>
    </section>
  )
}
