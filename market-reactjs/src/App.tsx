import { Route, Routes } from "react-router-dom";
import { BrowserRouter } from "react-router-dom";
import Header from "./layout/Header";
import SignIn from "./pages/SignIn";
import SignUp from "./pages/SignUp";
import Profile from "./pages/Profile";
import About from "./pages/About";
import Home from "./pages/Home";
import CardDetail from "./pages/CardDetail";
import Footer from "./layout/Footer";
import CardCreate from "./pages/CardCreate";

function App() {
  return (
    <BrowserRouter>
      <Header />
      <Routes>
        <Route path="" Component={Home} />
        <Route path="/sign-in" Component={SignIn} />
        <Route path="/sign-up" Component={SignUp} />
        <Route path="/profile" Component={Profile} />
        <Route path="/about" Component={About} />
        <Route path="/card-detail" Component={CardDetail} />
        <Route path="/card-create" Component={CardCreate} />
      </Routes>
      <Footer />
    </BrowserRouter>
  );
}

export default App;
