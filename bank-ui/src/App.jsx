// src/App.jsx

import { useState } from "react";
import BankSelector from "./components/BankSelector";
import AccountList from "./components/AccountList";
import TransferForm from "./components/TransferForm";

function App() {
  const [selectedBank, setSelectedBank] = useState("A");

  return (
    <div style={{ padding: "20px" }}>
      <h1>Sistema Bancario Distribuido (Ricart & Agrawala)</h1>

      <BankSelector
        selectedBank={selectedBank}
        setSelectedBank={setSelectedBank}
      />

      <AccountList selectedBank={selectedBank} />

      <TransferForm selectedBank={selectedBank} />
    </div>
  );
}

export default App;
