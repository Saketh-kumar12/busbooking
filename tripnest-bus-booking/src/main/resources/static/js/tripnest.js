document.addEventListener('DOMContentLoaded', () => {

    /*
     * ============================================================
     * TRIPNEST GLOBAL JAVASCRIPT
     * ============================================================
     */


    /*
     * ============================================================
     * 1. LOCAL DATE HELPER
     * ============================================================
     *
     * Returns today's date in local timezone.
     *
     * Format:
     * YYYY-MM-DD
     *
     * Avoids the UTC problem caused by:
     * new Date().toISOString()
     */
    function getLocalDateString() {

        const today = new Date();

        const year = today.getFullYear();

        const month = String(
            today.getMonth() + 1
        ).padStart(2, '0');

        const day = String(
            today.getDate()
        ).padStart(2, '0');

        return `${year}-${month}-${day}`;
    }


    /*
     * ============================================================
     * 2. FORM CONFIRMATION
     * ============================================================
     *
     * Example:
     *
     * <form data-confirm="Are you sure?">
     *
     * The user must confirm before the form is submitted.
     */
    document
        .querySelectorAll('form[data-confirm]')
        .forEach(form => {

            form.addEventListener('submit', event => {

                const message =
                    form.getAttribute('data-confirm') ||
                    'Are you sure you want to continue?';

                if (!window.confirm(message)) {

                    event.preventDefault();
                }
            });
        });


    /*
     * ============================================================
     * 3. BOOKING DATE VALIDATION
     * ============================================================
     *
     * Automatically prevents selecting a date before today
     * for date fields inside:
     *
     * .booking-search
     *
     * Example:
     *
     * <form class="booking-search">
     *     <input type="date" name="travelDate">
     * </form>
     */
    document
        .querySelectorAll('input[type="date"]')
        .forEach(input => {

            if (
                !input.getAttribute('min') &&
                input.name &&
                /date/i.test(input.name) &&
                input.closest('.booking-search')
            ) {

                input.min = getLocalDateString();
            }
        });


    /*
     * ============================================================
     * 4. GENERIC FORM LOADING STATE
     * ============================================================
     *
     * Normal HTML forms will:
     *
     * 1. Disable submit button
     * 2. Change button text to "Processing…"
     *
     * Forms with:
     *
     * data-no-loading
     *
     * or
     *
     * data-payment-form
     *
     * are ignored.
     *
     * This is important because the TripNest payment page
     * handles its own AJAX loading state.
     */
    document
        .querySelectorAll(
            'button[type="submit"], input[type="submit"]'
        )
        .forEach(button => {

            const form = button.closest('form');

            if (!form) {
                return;
            }


            /*
             * Do not interfere with forms that have
             * their own JavaScript handling.
             */
            if (
                form.hasAttribute('data-no-loading') ||
                form.hasAttribute('data-payment-form')
            ) {
                return;
            }


            /*
             * Prevent attaching the same submit listener
             * multiple times if this script is loaded again.
             */
            if (
                form.dataset.tripnestLoadingAttached === 'true'
            ) {
                return;
            }

            form.dataset.tripnestLoadingAttached = 'true';


            form.addEventListener('submit', () => {

                setTimeout(() => {

                    /*
                     * Save original button text.
                     */
                    button.dataset.originalText =
                        button.textContent;


                    /*
                     * Disable button to prevent
                     * duplicate submissions.
                     */
                    button.disabled = true;


                    /*
                     * Show processing state.
                     */
                    if (
                        button.tagName.toLowerCase() === 'input'
                    ) {

                        button.value = 'Processing…';

                    } else {

                        button.textContent = 'Processing…';
                    }

                }, 0);
            });
        });


    /*
     * ============================================================
     * 5. PREVENT DOUBLE CLICK ON NORMAL ACTION BUTTONS
     * ============================================================
     *
     * This does NOT affect:
     *
     * - payment buttons
     * - buttons inside data-no-loading forms
     * - buttons inside data-payment-form forms
     *
     * It only helps ordinary action buttons.
     */
    document
        .querySelectorAll('button[data-loading]')
        .forEach(button => {

            if (
                button.dataset.tripnestLoadingAttached === 'true'
            ) {
                return;
            }

            button.dataset.tripnestLoadingAttached = 'true';

            button.addEventListener('click', () => {

                button.disabled = true;

                if (
                    button.tagName.toLowerCase() === 'input'
                ) {

                    button.value = 'Processing…';

                } else {

                    button.textContent = 'Processing…';
                }
            });
        });


    /*
     * ============================================================
     * 6. AUTO-HIDE ALERTS
     * ============================================================
     *
     * Optional support for:
     *
     * .alert[data-auto-hide]
     *
     * Example:
     *
     * <div class="alert" data-auto-hide>
     *     Booking successful
     * </div>
     */
    document
        .querySelectorAll('[data-auto-hide]')
        .forEach(element => {

            const delay =
                parseInt(
                    element.getAttribute('data-auto-hide'),
                    10
                ) || 5000;

            setTimeout(() => {

                element.style.transition =
                    'opacity 0.3s ease';

                element.style.opacity = '0';

                setTimeout(() => {

                    element.remove();

                }, 300);

            }, delay);
        });


    /*
     * ============================================================
     * 7. SEAT SELECTION HELPER
     * ============================================================
     *
     * Keeps track of selected seats if a seat-selection page
     * contains:
     *
     * .seat input[type="checkbox"]
     *
     * This is only visual/client-side support.
     *
     * Actual seat validation MUST remain on the backend.
     */
    const seatInputs =
        document.querySelectorAll(
            '.seat input[type="checkbox"]'
        );

    if (seatInputs.length > 0) {

        seatInputs.forEach(input => {

            input.addEventListener('change', () => {

                const selectedSeats =
                    document.querySelectorAll(
                        '.seat input[type="checkbox"]:checked'
                    );

                /*
                 * Optional selected seat count element.
                 *
                 * Example:
                 *
                 * <span id="selectedSeatCount"></span>
                 */
                const countElement =
                    document.getElementById(
                        'selectedSeatCount'
                    );

                if (countElement) {

                    countElement.textContent =
                        selectedSeats.length;
                }


                /*
                 * Optional selected seat summary.
                 *
                 * Example:
                 *
                 * <span id="selectedSeatNumbers"></span>
                 */
                const numbersElement =
                    document.getElementById(
                        'selectedSeatNumbers'
                    );

                if (numbersElement) {

                    const numbers =
                        Array.from(selectedSeats)
                            .map(seat => {

                                const label =
                                    document.querySelector(
                                        `label[for="${seat.id}"]`
                                    );

                                return label
                                    ? label.textContent.trim()
                                    : seat.value;
                            });

                    numbersElement.textContent =
                        numbers.join(', ');
                }
            });
        });
    }


    /*
     * ============================================================
     * 8. PAYMENT PAGE PROTECTION
     * ============================================================
     *
     * The payment page uses AJAX rather than a normal form.
     *
     * Therefore this global JS must NOT try to handle
     * the payment buttons.
     *
     * The payment page itself handles:
     *
     * - Creating payment
     * - Simulating success
     * - Simulating failure
     * - Disabling buttons
     * - Showing errors
     *
     * This section intentionally does not attach click handlers
     * to #pay or #fail.
     */


    /*
     * ============================================================
     * 9. BACK BUTTON PROTECTION
     * ============================================================
     *
     * Prevent accidental submission when Enter is pressed
     * inside certain search forms.
     *
     * Only enabled when the form explicitly contains:
     *
     * data-prevent-enter-submit
     */
    document
        .querySelectorAll(
            'form[data-prevent-enter-submit]'
        )
        .forEach(form => {

            form.addEventListener('keydown', event => {

                if (
                    event.key === 'Enter' &&
                    event.target.tagName !== 'TEXTAREA'
                ) {

                    event.preventDefault();
                }
            });
        });


    /*
     * ============================================================
     * 10. DEBUG MESSAGE
     * ============================================================
     *
     * Helpful during development.
     *
     * Remove this later if you don't want console output.
     */
    console.log('TripNest JavaScript loaded successfully.');

});