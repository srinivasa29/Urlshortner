document.addEventListener("DOMContentLoaded", () => {
    const urlParams = new URLSearchParams(window.location.search);
    const shortUrl = decodeURIComponent(urlParams.get("shortUrl") || '');
    const safety = decodeURIComponent(urlParams.get("safety") || 'safe');

    const shortLink = document.getElementById("shortLink");
    const safetyStatus = document.getElementById("safetyStatus");

    if (shortUrl) {
        shortLink.href = shortUrl;
        shortLink.textContent = shortUrl;
    } else {
        shortLink.textContent = "No shortened URL available";
        shortLink.href = "#";
    }

    safetyStatus.textContent = safety === "safe" ? "URL is safe!" : "Warning: This URL may be unsafe!";
    safetyStatus.style.color = safety === "safe" ? "green" : "red";
});