// src/components/TransferForm.jsx

import { useState } from "react";
import { localTransfer, crossTransfer } from "../api/bankApi";

export default function TransferForm({ selectedBank }) {
  const [fromAccount, setFromAccount] = useState("");
  const [toAccount, setToAccount] = useState("");
  const [amount, setAmount] = useState("");
  const [targetBank, setTargetBank] = useState("");

  async function handleLocal() {
    const status = await localTransfer(selectedBank, {
      fromAccount,
      toAccount,
      amount: parseFloat(amount),
    });

    alert(status === 200 ? "Transferencia local exitosa" : "Error en la transferencia local");
  }

  async function handleCross() {
    const status = await crossTransfer(selectedBank, {
      fromAccount,
      toAccount,
      amount: parseFloat(amount),
      targetBankUrl: targetBank,
    });

    alert(status === 200 ? "Transferencia interbancaria exitosa" : "Error en transferencia interbancaria");
  }

  return (
    <div>
      <h3>Realizar Transferencia</h3>

      <input
        placeholder="Cuenta origen"
        value={fromAccount}
        onChange={(e) => setFromAccount(e.target.value)}
      />

      <input
        placeholder="Cuenta destino"
        value={toAccount}
        onChange={(e) => setToAccount(e.target.value)}
      />

      <input
        type="number"
        placeholder="Monto"
        value={amount}
        onChange={(e) => setAmount(e.target.value)}
      />

      <h4>Interbancaria (opcional)</h4>
      <select
        value={targetBank}
        onChange={(e) => setTargetBank(e.target.value)}
      >
        <option value="">---</option>
        <option value="http://bancoA:8081">Banco A</option>
        <option value="http://bancoB:8082">Banco B</option>
        <option value="http://bancoC:8083">Banco C</option>
      </select>

      <div>
        <button onClick={handleLocal}>Transferencia Local</button>
        <button onClick={handleCross}>Transferencia Interbancaria</button>
      </div>
    </div>
  );
}
