(function () {
    'use strict';

    var reduceMotion = window.matchMedia('(prefers-reduced-motion: reduce)').matches;
    var canHover = window.matchMedia('(hover: hover) and (pointer: fine)').matches;

    /* Блик «жидкого стекла» следует за курсором */
    if (!reduceMotion && canHover) {
        document.querySelectorAll('.sheen').forEach(function (el) {
            el.addEventListener('pointermove', function (e) {
                var r = el.getBoundingClientRect();
                el.style.setProperty('--mx', ((e.clientX - r.left) / r.width * 100) + '%');
                el.style.setProperty('--my', ((e.clientY - r.top) / r.height * 100) + '%');
            });
        });
    }

    /* Flash-сообщения: закрытие вручную и авто-скрытие */
    function dismiss(el) {
        el.classList.add('is-leaving');
        window.setTimeout(function () { el.remove(); }, 320);
    }

    document.querySelectorAll('[data-autodismiss]').forEach(function (el) {
        var timer = window.setTimeout(function () { dismiss(el); }, 7000);
        var close = el.querySelector('[data-close]');
        if (close) {
            close.addEventListener('click', function () {
                window.clearTimeout(timer);
                dismiss(el);
            });
        }
    });

    /* Имя и размер выбранного PDF */
    document.querySelectorAll('input[type=file][data-file-label]').forEach(function (input) {
        var out = document.querySelector(input.getAttribute('data-file-label'));
        if (!out) return;
        input.addEventListener('change', function () {
            var f = input.files && input.files[0];
            out.textContent = f
                ? f.name + ' · ' + (f.size / 1024 / 1024).toFixed(2) + ' МБ'
                : 'Файл не выбран';
            out.classList.toggle('is-set', !!f);
        });
    });
})();