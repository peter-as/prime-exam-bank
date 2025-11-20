// This module class is used in exams.js and questions.js as these pages share almost all their functionality

import Tags from 'https://cdn.jsdelivr.net/npm/bootstrap5-tags@1.7.13/+esm';

export class SearchModule {
    constructor() {
        // DOM elements
        this.tagsBar = document.getElementById('prime_tags-bar');
        this.searchBar = document.getElementById('prime_search-bar');
        this.searchBtn = document.getElementById('prime_search-button');
        this.filterDateLower = document.getElementById('prime_filter-date-lower');
        this.filterDateUpper = document.getElementById('prime_filter-date-upper');
        this.ownerFilter = document.getElementById('prime_owner-filter');
        this.filterStatisticsOnly = document.getElementById('prime_filter-statistics-only');
        this.filterRirLower = document.getElementById('prime_filter-rir-lower');
        this.filterRirUpper = document.getElementById('prime_filter-rir-upper');
        this.filterDiffLower = document.getElementById('prime_filter-diff-lower');
        this.filterDiffUpper = document.getElementById('prime_filter-diff-upper');

        // URL params
        this.queryString = window.location.search;
        this.urlParams = new URLSearchParams(this.queryString);

        // Initialize values on to keep them aligned between refreshes
        this.tagColours = new Map();
        this.urlTags = this.urlParams.get('tags');
        this.urlSearch = this.urlParams.get('search');
        this.lowerDate = this.urlParams.get('lowerDate') === null ? null : new Date(this.urlParams.get('lowerDate'));
        this.upperDate = this.urlParams.get('upperDate') === null ? null : new Date(this.urlParams.get('upperDate'));
        this.ownerValue = this.urlParams.get('owner') === null ? '' : this.urlParams.get('owner');
        this.urlStatisticsOnly = this.urlParams.get('statisticsOnly') === null ? false : this.urlParams.get('statisticsOnly');
        this.urlRirLower = this.urlParams.get('lowerRir') === null ? null : this.urlParams.get('lowerRir');
        this.urlRirUpper = this.urlParams.get('upperRir') === null ? null : this.urlParams.get('upperRir');
        this.urlDiffLower = this.urlParams.get('lowerDiff') === null ? null : this.urlParams.get('lowerDiff');
        this.urlDiffUpper = this.urlParams.get('upperDiff') === null ? null : this.urlParams.get('upperDiff');

        // Setup
        if (this.searchBar) this.initializeSearch();
        if(this.tagsBar) this.initializeTags();
        if(this.ownerFilter) this.initializeOwner();
        if (this.filterStatisticsOnly) this.initializeStatisticsOnly();
        if (this.filterDateUpper && this.filterDateLower) this.initializeDates();
        if (this.filterRirUpper && this.filterRirLower) this.initializeRir();
        if (this.filterDiffUpper && this.filterDiffLower) this.initializeDiff();

        this.setupEventListeners();
    }

    checkMinMax(e) {
        let value = e.target.value,
            min = e.target.getAttribute('min'),
            max = e.target.getAttribute('max');

        if(value < min)
            this.value = min;
        else if(value > max)
            this.value = max;
    }

    getCurrentDateYYYYMMDD(date) {
        const offset = date.getTimezoneOffset();
        const localDate = new Date(date.getTime() - (offset * 60 * 1000));
        return localDate.toISOString().split('T')[0];
    }

    getContrast(colour) {
        let r, g, b;

        if (colour.startsWith("#")) {
            const hex = colour.replace("#", "");
            r = parseInt(hex.substring(0, 2), 16);
            g = parseInt(hex.substring(2, 4), 16);
            b = parseInt(hex.substring(4, 6), 16);
        } else {
            [r, g, b] = colour.match(/\d+/g).map(Number);
        }

        const brightness = ((r * 299) + (g * 587) + (b * 114)) / 1000;
        return brightness >= 128;

    }

    updateTags() {
        // Set Tag Colours
        const badges = document.querySelectorAll('.tags-badge');
        badges.forEach(badge => {
            const tagName = badge.textContent.trim();
            const colour = this.tagColours.get(tagName);
            if (colour) {
                const hexColour = `#${colour}`;
                badge.classList.remove('bg-primary', 'bg-secondary', 'bg-success', 'bg-danger', 'bg-warning', 'bg-info', 'bg-light', 'bg-dark', 'text-dark', 'text-light');
                badge.style.backgroundColor = hexColour;
                badge.classList.add('rounded-pill');
                if (this.getContrast(hexColour)) {
                    badge.classList.add('text-dark');
                } else {
                    badge.classList.add('text-light');
                }
            }
        });
    }

    initializeSearch() {
        this.searchBar.value = this.urlSearch;
    }

    initializeTags() {
        for (const tag of this.tagsBar.children) {
            const tagName = tag.textContent.trim();
            const colour = tag.dataset.colour;
            this.tagColours.set(tagName, colour);
        }

        let placeholder = "Add tags..."
        if (this.urlTags) {
            placeholder = '';
        }

        const settings = {
            allowNew: false,
            allowClear: true,
            placeholder: placeholder
        };
        this.tagsInstance = new Tags(this.tagsBar, settings);
        this.updateTags();

        // Set initial tags from URL
        if (this.urlTags) {
            const tagArray = this.urlTags.split(',');
            tagArray.forEach(tag => {
                this.tagsInstance.addItem(tag);
            });
            this.updateTags();
        }

        // Set tag colours to contrast with background
        for (const item of document.getElementsByClassName('prime_tags-div')) {
            if (this.getContrast(item.style.backgroundColor)) item.classList.add('text-dark');
        }

        if (window.location.pathname.endsWith("/edit")) {
            window.tagsInstance = this.tagsInstance;
        }

    }

    initializeDates() {
        if (this.lowerDate !== null) {
            this.filterDateUpper.min = this.getCurrentDateYYYYMMDD(this.lowerDate);
            this.filterDateLower.value = this.getCurrentDateYYYYMMDD(this.lowerDate);
        }
        if (this.upperDate !== null) {
            this.filterDateLower.max = this.getCurrentDateYYYYMMDD(this.upperDate);
            this.filterDateUpper.value = this.getCurrentDateYYYYMMDD(this.upperDate);
        }
        this.filterDateUpper.max = this.getCurrentDateYYYYMMDD(new Date());
    }

    initializeOwner() {
        this.ownerFilter.value = this.ownerValue;
    }

    initializeStatisticsOnly() {
        if (this.filterStatisticsOnly === null) return;
        this.filterStatisticsOnly.checked = this.urlStatisticsOnly === 'true';
    }

    initializeRir() {
        if (this.filterRirLower === null || this.filterRirUpper === null) return;

        this.filterRirLower.min = -1;
        this.filterRirUpper.min = -1;
        this.filterRirLower.max = 1;
        this.filterRirUpper.max = 1;
        this.filterRirLower.value = this.urlRirLower;
        this.filterRirUpper.value = this.urlRirUpper;
    }

    initializeDiff() {
        if (this.filterDiffLower === null || this.filterDiffUpper === null) return;

        this.filterDiffLower.min = 0;
        this.filterDiffUpper.min = 0;
        this.filterDiffLower.max = 1;
        this.filterDiffUpper.max = 1;
        this.filterDiffLower.value = this.urlDiffLower;
        this.filterDiffUpper.value = this.urlDiffUpper;
    }

    setupEventListeners() {
        if (this.tagsBar) {
            this.tagsBar.addEventListener('change', () => {
                const selectedTags = this.tagsInstance.getSelectedValues();
                this.tagsInstance.placeholder = selectedTags.length > 0 ? '' : 'Add tags...';
                this.updateTags()
            });
        }

        if (this.filterDiffUpper && this.filterDateLower) {
            this.filterDateLower.addEventListener('change', (e) => {
                this.filterDateUpper.min = e.target.value;
                this.checkMinMax(e);
            });

            this.filterDateUpper.addEventListener('change', (e) => {
                this.filterDateLower.max = e.target.value;
                this.checkMinMax(e);
            });
        }

        if (this.filterRirLower === null || this.filterRirUpper === null) return;
        if (this.filterDiffLower === null || this.filterDiffUpper === null) return;

        this.filterRirLower.addEventListener('change', (e) => {
            this.filterRirUpper.min = e.target.value;
            this.checkMinMax(e);
        });

        this.filterRirUpper.addEventListener('change', (e) => {
            this.filterRirLower.max = e.target.value;
            this.checkMinMax(e);
        });

        this.filterDiffLower.addEventListener('change', (e) => {
            this.filterDiffUpper.min = e.target.value;
            this.checkMinMax(e);
        });

        this.filterDiffUpper.addEventListener('change', (e) => {
            this.filterDiffLower.max = e.target.value;
            this.checkMinMax(e);
        });

    }

}