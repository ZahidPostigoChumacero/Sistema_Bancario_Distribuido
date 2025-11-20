// src/components/BankSelector.jsx

export default function BankSelector({ selectedBank, setSelectedBank }) {
  return (
    <div>
      <label>Seleccionar banco:</label>
      <select
        value={selectedBank}
        onChange={(e) => setSelectedBank(e.target.value)}
      >
        <option value="A">Banco A</option>
        <option value="B">Banco B</option>
        <option value="C">Banco C</option>
      </select>
    </div>
  );
}
