<!Doctype>
<html>
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title data-i18n="html.title"></title>

    <!-- Load Tailwind CSS -->
    <script src="https://cdn.tailwindcss.com"></script>
    <script src="https://cdn.jsdelivr.net/npm/@tailwindplus/elements@1" type="module"></script>    
    
    <!-- Load css -->
    <link rel="stylesheet" href="../assets/css/app.css" type="text/css"/>
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=Zalando+Sans+SemiExpanded:ital,wght@0,200..900;1,200..900&display=swap" rel="stylesheet">


    <!-- Load jquery -->
    <script src="https://code.jquery.com/jquery-3.7.1.min.js"></script>
    
    <!-- Load JS -->
    <script type="text/javascript" src="../assets/js/common.js"></script>    
    <script type="text/javascript" src="../assets/js/app.js"></script>
    <script type="text/javascript" src="../assets/js/constants.js"></script>
    <script type="text/javascript" src="../assets/js/lang.js"></script>
    <script type="text/javascript" src="../assets/js/modal-html.js"></script>
    <script type="text/javascript" src="../assets/js/style.js"></script>
    <script type="text/javascript" src="../assets/js/users.js"></script>
    <script type="text/javascript" src="../assets/js/events.js"></script>
    <script type="text/javascript" src="../assets/js/dashboard.js"></script>
</head>
<body>

    <div id="login-form-container" style="display: none">
        <div id="login-form">
        </div>
    </div>

    <!-- Navigation -->
    <nav class="navbar" id="navbar">
        <div class="nav-container">

            <div class="logo">
                <div class="logo-icon">
                    <img src="../assets/images/dummuylogo.png" alt="Smart Moi"/>
                </div>
            </div>

            <ul class="nav-links">
                <li>
                    <select id="language-switcher" class="language-select" onchange="changeLanguage(this.value)">
                        <option value="en">English</option>
                        <option value="ta">Tamil</option>
                    </select>
                </li>
                <li><a class="btn-primary" data-i18n="nav.get.started" onclick="openLoginForm()"></a></li>
            </ul>
        </div>
    </nav>

    <!-- Hero Section -->
    <section class="hero">
        <div class="hero-container">
            <div class="hero-content">

                <h1>
                    <span data-i18n="hero.title"></span>
                    <span class="gradient-text" data-i18n="hero.title.gradient"></span>
                </h1>

                <p data-i18n="hero.description"></p>
            </div>

            <div class="hero-image">
                <div class="mockup">
                    <div style="background: linear-gradient(135deg, #7c3aed 0%, #a855f7 100%); height: 60px; border-radius: 10px; margin-bottom: 20px; display: flex; align-items: center; padding: 0 20px; color: white; font-weight: bold;">
                        Dashboard Overview
                    </div>
                    <div style="display: grid; grid-template-columns: repeat(2, 1fr); gap: 15px; margin-bottom: 20px;">
                        <div style="background: #f3f4f6; padding: 20px; border-radius: 10px;">
                            <div style="font-size: 0.9rem; color: #6b7280; margin-bottom: 5px;">Total Moi</div>
                            <div style="font-size: 1.8rem; font-weight: bold; color: #7c3aed;">2,55,000</div>
                        </div>
                        <div style="background: #f3f4f6; padding: 20px; border-radius: 10px;">
                            <div style="font-size: 0.9rem; color: #6b7280; margin-bottom: 5px;">Events</div>
                            <div style="font-size: 1.8rem; font-weight: bold; color: #10b981;">12</div>
                        </div>
                    </div>
                    <div style="background: #f9fafb; padding: 20px; border-radius: 10px; border: 1px solid #e5e7eb;">
                        <div style="font-weight: 600; margin-bottom: 15px; color: #1f2937;">Recent Entries</div>
                        <div style="display: flex; justify-content: space-between; margin-bottom: 10px; font-size: 0.9rem;">
                            <span style="color: #6b7280;">Venkatesh Uncle</span>
                            <span style="color: #7c3aed; font-weight: 600;">5,000</span>
                        </div>
                        <div style="display: flex; justify-content: space-between; margin-bottom: 10px; font-size: 0.9rem;">
                            <span style="color: #6b7280;">Meena Aunty</span>
                            <span style="color: #7c3aed; font-weight: 600;">3,000</span>
                        </div>
                        <div style="display: flex; justify-content: space-between; font-size: 0.9rem;">
                            <span style="color: #6b7280;">Suresh Family</span>
                            <span style="color: #7c3aed; font-weight: 600;">    10,000</span>
                        </div>
                    </div>
            </div>
        </div>
    </section>

    <!-- Features Section -->
    <section class="features" id="features">
        <div class="features-container">

            <h2 class="section-title" data-i18n="features.title"></h2>
            <p class="section-subtitle" data-i18n="features.subtitle"></p>

            <div class="features-grid">

                <!-- Feature 1 -->
                <div class="feature-card">
                    <div class="feature-icon">
                        <img src="../assets/images/user.png" alt="user"/>
                    </div>
                    <h3 data-i18n="feature1.title"></h3>
                    <p data-i18n="feature1.desc"></p>
                </div>

                <!-- Feature 2 -->
                <div class="feature-card">
                    <div class="feature-icon">
                        <img src="../assets/images/event.png" alt="user"/>
                    </div>
                    <h3 data-i18n="feature2.title"></h3>
                    <p data-i18n="feature2.desc"></p>
                </div>

                <!-- Feature 3 -->
                <div class="feature-card">
                    <div class="feature-icon">
                        <img src="../assets/images/analytics.png" alt="user"/>
                    </div>
                    <h3 data-i18n="feature3.title"></h3>
                    <p data-i18n="feature3.desc"></p>
                </div>

                <!-- Feature 4 -->
                <div class="feature-card">
                    <div class="feature-icon">
                        <img src="../assets/images/secure.png" alt="user"/>
                    </div>
                    <h3 data-i18n="feature4.title"></h3>
                    <p data-i18n="feature4.desc"></p>
                </div>

                <!-- Feature 5 -->
                <div class="feature-card">
                    <div class="feature-icon">
                        <img src="../assets/images/data.png" alt="user"/>
                    </div>
                    <h3 data-i18n="feature5.title"></h3>
                    <p data-i18n="feature5.desc"></p>
                </div>

            </div>
        </div>
    </section>

    <!-- How it Works Section -->
    <section class="how-it-works" id="how-it-works">
        <div class="steps-container">

            <h2 class="section-title" data-i18n="how.it.works.title"></h2>
            <p class="section-subtitle" data-i18n="how.it.works.subtitle"></p>

            <div class="step">
                <div class="step-number">1</div>
                <div class="step-content">
                    <h3 data-i18n="step1.title"></h3>
                    <p data-i18n="step1.desc"></p>
                </div>
            </div>

            <div class="step">
                <div class="step-number">2</div>
                <div class="step-content">
                    <h3 data-i18n="step2.title"></h3>
                    <p data-i18n="step2.desc"></p>
                </div>
            </div>

            <div class="step">
                <div class="step-number">3</div>
                <div class="step-content">
                    <h3 data-i18n="step3.title"></h3>
                    <p data-i18n="step3.desc"></p>
                </div>
            </div>

            <div class="step">
                <div class="step-number">4</div>
                <div class="step-content">
                    <h3 data-i18n="step4.title"></h3>
                    <p data-i18n="step4.desc"></p>
                </div>
            </div>

        </div>
    </section>

    <!-- Footer -->
    <footer>
        <div class="footer-container">
            <div class="footer-about">
                <div class="logo-icon">
                    <img src="../assets/images/dummuylogo.png" alt="Smart Moi"/>
                </div>
            </div>

            <div class="footer-bottom">
                <p data-i18n="footer.copyright"></p>
            </div>
        </div>
    </footer>

    <div id="overlay" style="display: none"><div>
</body>
</html>
