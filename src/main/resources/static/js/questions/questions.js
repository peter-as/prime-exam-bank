import {SearchModule} from '/js/modules/search.js';

const searchModule = new SearchModule();

if (searchModule.searchBtn) {
    searchModule.searchBtn.addEventListener('click', (_) => {
        let selectedTags = [];
        document.querySelectorAll('.tags-badge').forEach(badge => selectedTags.push(badge.textContent));
        selectedTags = selectedTags.join(',');

        window.location.href = (`/questions?` +
            `${searchModule.searchBar.value ? `search=${searchModule.searchBar.value}&` : ''}` +
            `${searchModule.filterDateLower.value ? `lowerDate=${searchModule.filterDateLower.value}&` : ''}` +
            `${searchModule.filterDateUpper.value ? `upperDate=${searchModule.filterDateUpper.value}&` : ''}` +
            `${selectedTags ? `tags=${selectedTags}&` : ''}` +
            `${searchModule.ownerFilter.value ? `owner=${searchModule.ownerFilter.value}&` : ''}` +
            `${searchModule.filterStatisticsOnly.checked ? `&statisticsOnly=${searchModule.filterStatisticsOnly.checked}&` : ''}` +
            `${searchModule.filterRirLower.value ? `lowerRir=${searchModule.filterRirLower.value}&` : ''}` +
            `${searchModule.filterRirUpper.value ? `upperRir=${searchModule.filterRirUpper.value}&` : ''}` +
            `${searchModule.filterDiffLower.value ? `lowerDiff=${searchModule.filterDiffLower.value}&` : ''}` +
            `${searchModule.filterDiffUpper.value ? `upperDiff=${searchModule.filterDiffUpper.value}&` : ''}`)
            .replace(/[&?]$/, '');
    });
}

const rirs = document.getElementsByClassName('prime_question-rir');
const difficulties = document.getElementsByClassName('prime_question-difficulty');

// Set colors for rir and difficulty
function redToGreenHex(value) {
    // Clamp value between 0 and 1
    value = Math.max(0, Math.min(1, value)) * 2;

    let red = 0;
    let green = 0;
    let blue = 0;
    if (value < 1) {
        // Interpolate between red (255,0,0) and yellow (255,255,0)
        red = 255;
        green = Math.round(255 * (value / 2));
    } else {
        const adjustedValue = value - 1;
        // Interpolate between yellow (255,255,0) and green (0,255,0)
        red = Math.round(255 * (1 - (adjustedValue / 2)));
        green = 255;
    }

    // Convert RGB to hex
    const toHex = (c) => c.toString(16).padStart(2, '0');
    return `#${toHex(red)}${toHex(green)}${toHex(blue)}`;
}

for (let element of rirs) {
    let value = (Number(element.dataset.rir));

    // Range of Rir is [-1, 1], by multiplying by 2.5 the range becomes [-2.5, 2.5]
    // Color function clamps input to [0, 1]
    // Rir < 0.0 is red.
    // 0.0 < Rir < 0.4 is in linear red-green gradient
    // 0.4 < Rir is green
    let adjustedRangeValue = value * 2.5;

    element.style.backgroundColor = redToGreenHex(adjustedRangeValue);
}

for (let element of difficulties) {
    let value = Number(element.dataset.pointsfraction);
    element.style.backgroundColor = redToGreenHex(value);
}