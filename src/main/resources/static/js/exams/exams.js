import { SearchModule } from '/js/modules/search.js';

const searchModule = new SearchModule();

searchModule.searchBtn.addEventListener('click', (_) => {
    let selectedTags = [];
    document.querySelectorAll('.tags-badge').forEach(badge => selectedTags.push(badge.textContent));
    selectedTags = selectedTags.join(',');

    window.location.href = (`/exams?${searchModule.searchBar.value ? `search=${searchModule.searchBar.value}&` : ''}` +
        `${searchModule.filterDateLower.value ? `lowerDate=${searchModule.filterDateLower.value}&` : ''}` +
        `${searchModule.filterDateUpper.value ? `upperDate=${searchModule.filterDateUpper.value}&` : ''}` +
        `${selectedTags ? `tags=${selectedTags}&` : ''}` +
        `${searchModule.ownerFilter.value ? `owner=${searchModule.ownerFilter.value}` : ''}`)
        .replace(/[&?]$/, '');
});