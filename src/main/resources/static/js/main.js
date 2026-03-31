document.addEventListener('DOMContentLoaded', function () {

    // Star rating interaction
    var starRating = document.getElementById('starRating');
    if (starRating) {
        var stars = starRating.querySelectorAll('.star');
        var starsInput = document.getElementById('starsInput');

        stars.forEach(function (star) {
            star.addEventListener('click', function () {
                var value = parseInt(this.getAttribute('data-value'));
                starsInput.value = value;
                stars.forEach(function (s) {
                    var sv = parseInt(s.getAttribute('data-value'));
                    s.classList.toggle('active', sv <= value);
                });
            });

            star.addEventListener('mouseenter', function () {
                var value = parseInt(this.getAttribute('data-value'));
                stars.forEach(function (s) {
                    var sv = parseInt(s.getAttribute('data-value'));
                    s.classList.toggle('active', sv <= value);
                });
            });
        });

        starRating.addEventListener('mouseleave', function () {
            var current = parseInt(starsInput.value);
            stars.forEach(function (s) {
                var sv = parseInt(s.getAttribute('data-value'));
                s.classList.toggle('active', sv <= current);
            });
        });
    }

    // Delete confirmation
    document.querySelectorAll('.btn-danger').forEach(function (btn) {
        btn.addEventListener('click', function (e) {
            if (!confirm('Вы уверены?')) {
                e.preventDefault();
            }
        });
    });

    // Fade-in animation for cards
    var cards = document.querySelectorAll('.card');
    cards.forEach(function (card, index) {
        card.style.opacity = '0';
        card.style.transform = 'translateY(20px)';
        card.style.transition = 'opacity 0.4s ease, transform 0.4s ease';
        setTimeout(function () {
            card.style.opacity = '1';
            card.style.transform = 'translateY(0)';
        }, 80 * index);
    });

    // Auto-hide alerts after 4 seconds
    document.querySelectorAll('.alert').forEach(function (alert) {
        setTimeout(function () {
            alert.style.transition = 'opacity 0.5s';
            alert.style.opacity = '0';
            setTimeout(function () { alert.remove(); }, 500);
        }, 4000);
    });
});
