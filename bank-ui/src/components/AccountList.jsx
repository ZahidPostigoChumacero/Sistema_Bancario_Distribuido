// src/components/AccountList.jsx

import { useEffect, useState } from "react";
import { getAccounts } from "../api/bankApi";

export default function AccountList({ selectedBank }) {
  const [accounts, setAccounts] = useState([]);

  useEffect(() => {
    async function load() {
      try {
        const data = await getAccounts(selectedBank);
        setAccounts(data);
      } catch (e) {
        console.error("Error cargando cuentas:", e);
        setAccounts([]); // por si hay error, deja la lista vacía
      }
    }
    load();
  }, [selectedBank]);

  return (
    <div>
      <h3>Cuentas del Banco {selectedBank}</h3>
      {accounts.length === 0 && <p>No hay cuentas cargadas.</p>}
      <ul>
        {accounts.map((acc) => (
          <li key={acc.accountId}>
            {acc.accountId} — {acc.currency} — S/. {acc.balance}
          </li>
        ))}
      </ul>
    </div>
  );
}
