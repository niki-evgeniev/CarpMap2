(function ($) {
    "use strict";

    //Spinner
    var spinner = function () {
        setTimeout(function () {
            if ($('#spinner').length > 0) {
                $('#spinner').removeClass('show');
            }
        }, 1);
    };
    spinner(0);


    // Sticky navigation only on desktop screens.
    var desktopNavigation = window.matchMedia("(min-width: 1200px) and (hover: hover) and (pointer: fine)");
    function updateNavbar() {
        var sticky = desktopNavigation.matches && $(window).scrollTop() > 45;
        $(".cm-navbar").toggleClass("sticky-top shadow-sm", sticky);
    }
    $(window).on("scroll resize", updateNavbar);
    desktopNavigation.addEventListener("change", updateNavbar);
    updateNavbar();


    // Back to top button
   $(window).scroll(function () {
    if ($(this).scrollTop() > 300) {
        $('.back-to-top').fadeIn('slow');
    } else {
        $('.back-to-top').fadeOut('slow');
    }
    });
    $('.back-to-top').click(function () {
        $('html, body').animate({scrollTop: 0}, 1500, 'easeInOutExpo');
        return false;
    }); 

})(jQuery);

