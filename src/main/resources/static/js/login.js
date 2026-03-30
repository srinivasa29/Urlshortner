document.getElementById("loginForm").addEventListener("submit", async (e) => {
    e.preventDefault();

    const username = document.getElementById("username").value;
    const password = document.getElementById("password").value;

    const response = await fetch("/api/auth/login", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ username, password })
    });

    if (response.ok) {
        const data = await response.json();

        // Save JWT
        localStorage.setItem("token", data.token);

        // 🔥 REDIRECT TO DASHBOARD
        window.location.href = "dashboard.html";
    } else {
        alert("Invalid login credentials.");
    }
});
