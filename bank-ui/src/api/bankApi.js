// src/api/bankApi.js

const BANKS = {
  A: "http://localhost:8081",
  B: "http://localhost:8082",
  C: "http://localhost:8083",
};

// Obtener cuentas
export async function getAccounts(bank) {
  const res = await fetch(`${BANKS[bank]}/accounts`);
  if (!res.ok) throw new Error("Error obteniendo cuentas");
  return res.json();
}

// Transferencia local
export async function localTransfer(bank, data) {
  const res = await fetch(`${BANKS[bank]}/transactions/local`, {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify(data),
  });

  return res.status;
}

// Transferencia interbancaria
export async function crossTransfer(bank, data) {
  const res = await fetch(`${BANKS[bank]}/transactions/cross`, {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify(data),
  });

  return res.status;
}
