
/*
  Function to render the footer content into the page
*/

// Function to render footer
function renderFooter() {

    // Select the footer element from the DOM
    const footer = document.getElementById("footer");

    // Insert Footer HTML Content
    footer.innerHTML = `
        <footer class="footer">

            <!-- Footer Container -->
            <div class="footer-container">

                <!-- Hospital Logo and Copyright Info -->
                <div class="footer-logo">

                    <img src="../assets/images/logo/logo.png"
                         alt="Hospital CMS Logo">

                    <p>
                        &copy; Copyright 2025. All Rights Reserved by Hospital CMS.
                    </p>

                </div>

                <!-- Footer Links Section -->
                <div class="footer-links">

                    <!-- Company Links -->
                    <div class="footer-column">

                        <h4>Company</h4>

                        <a href="#">About</a>
                        <a href="#">Careers</a>
                        <a href="#">Press</a>

                    </div>

                    <!-- Support Links -->
                    <div class="footer-column">

                        <h4>Support</h4>

                        <a href="#">Account</a>
                        <a href="#">Help Center</a>
                        <a href="#">Contact Us</a>

                    </div>

                    <!-- Legal Links -->
                    <div class="footer-column">

                        <h4>Legals</h4>

                        <a href="#">Terms & Conditions</a>
                        <a href="#">Privacy Policy</a>
                        <a href="#">Licensing</a>

                    </div>

                </div>

            </div>

        </footer>
    `;
}

// Call renderFooter function
renderFooter();
