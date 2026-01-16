import { useState } from "react";
import "./App.css";

function App() {
  const [message, setMessage] = useState("");
  const [response, setResponse] = useState("");

  const sendMessage = async () => {
    const res = await fetch("http://localhost:8082/chat", {
      method: "POST",
      headers: {
        "Content-Type": "text/plain"
      },
      body: message
    });

    const data = await res.text();
    setResponse(data);
  };

  return (
    <div style={{ padding: "40px" }}>
      <h2>Adaptive AI Chatbot</h2>

      <textarea
        rows="4"
        cols="60"
        value={message}
        onChange={(e) => setMessage(e.target.value)}
        placeholder="Ask something..."
      />

      <br /><br />

      <button onClick={sendMessage}>Send</button>

      <h3>Response:</h3>
      <pre>{response}</pre>
    </div>
  );
}

export default App;
