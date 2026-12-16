import { useEffect, useState } from "react";

export default function App() {
  const [data, setData] = useState(null);
  const [error, setError] = useState(null);

  useEffect(() => {
    fetch("/api/spaces")
      .then((r) => (r.ok ? r.json() : Promise.reject(new Error(r.status))))
      .then(setData)
      .catch((e) => setError(e.message));
  }, []);

  if (error) return <main className="app"><p className="error">Erreur de chargement : {error}</p></main>;
  if (!data) return <main className="app"><p>Chargement…</p></main>;

  return (
    <main className="app">
      <h1>Green Oasis</h1>
      <p className="totals">
        {data.totals.count} espaces · {(data.totals.area / 10000).toFixed(2)} ha · {data.totals.trees} arbres
      </p>
      <ul className="spaces">
        {data.items.map((s) => (
          <li key={s.id}>
            <span className="name">{s.name}</span>
            <span className="city">{s.city}</span>
            <span className="area">{s.area.toLocaleString("fr-FR")} m²</span>
          </li>
        ))}
      </ul>
    </main>
  );
}
