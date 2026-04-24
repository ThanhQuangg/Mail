import {
  BrowserRouter as Router,
  Routes,
  Route,
  Navigate,
} from "react-router-dom";
import Login from "./pages/Auth/Login";
import Register from "./pages/Auth/Register";
import EmailDetail from "./pages/Email/EmailDetail";
import ForwardEmail from "./pages/Email/ForwardEmail";
import Compose from "./components/Compose";
import MailLayout from "./pages/Email/MailLayout";
import Layout from "./components/Layout";

const App = () => {
  const basename = import.meta.env.MODE === 'production' ? '/mail' : '/';
  return (
    <Router basename={basename}>
      <Routes>
        {/* Auth */}
        <Route path="/login" element={<Login />} />
        <Route path="/register" element={<Register />} />

        {/* Main layout */}
        <Route element={<Layout />}>
          {/* Mail layout */}
          <Route path="/" element={<MailLayout />}>
            {/* Redirect mặc định */}
            <Route index element={<Navigate to="/inbox" replace />} />

            {/* Folder chỉ để đổi URL */}
            <Route path=":folder" element={null} />
            <Route path="tags/:tagName" element={null} />

            {/* Email detail */}
            <Route path="email/:id" element={<EmailDetail />} />
          </Route>

          {/* Ngoài mail layout */}
          <Route path="/compose" element={<Compose />} />
          <Route path="/email/:emailId/forward" element={<ForwardEmail />} />
        </Route>
      </Routes>
    </Router>
  );
};

export default App;
