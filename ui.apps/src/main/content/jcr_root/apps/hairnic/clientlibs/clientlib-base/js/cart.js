async function getCsrfToken() {
  const res = await fetch("/libs/granite/csrf/token.json", { credentials: "same-origin" });
  const data = await res.json();
  return data.token;
}

document.addEventListener("DOMContentLoaded", async function () {
  const csrfToken = await getCsrfToken();
console.log(csrfToken);
  document.querySelectorAll(".add-to-cart").forEach(button => {
    button.addEventListener("click", async function () {
      const payload = {
        id: this.dataset.productId,
        name: this.dataset.productName,
        image: this.dataset.productImage,
        link: this.dataset.productLink,
        price: Number(this.dataset.productPrice),
        action: "add"
      };
console.log(payload);
      const res = await fetch("/bin/cart/add", {
        method: "POST",
        headers: {
          "Content-Type": "application/json",
          "CSRF-Token": csrfToken
        },
        body: JSON.stringify(payload),
        credentials: "same-origin"
      });

      const data = await res.json();
      document.querySelector(".cart-count").textContent = data.cartItems;
    });
  });
});
