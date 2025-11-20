import { SearchModule } from '/js/modules/search.js';

const searchModule = new SearchModule();

searchModule.searchBtn.addEventListener('click', (_) => {
    let selectedTags = [];
    document.querySelectorAll('.tags-badge').forEach(badge => selectedTags.push(badge.textContent));
    selectedTags = selectedTags.join(',');

    window.location.href = (`/drafts?` +
        `${searchModule.searchBar.value ? `search=${searchModule.searchBar.value}&` : ''}` +
        `${selectedTags ? `tags=${selectedTags}&` : ''}`)
        .replace(/[&?]$/, '');
});


const draftsBtn = document.getElementById('drafts-btn');
const sharedBtn = document.getElementById('shared-btn');
// display two possible kinds of views for the user: My Drafts and Shared with Me
draftsBtn.addEventListener('click', () => {
    document.getElementById("draftsView").style.display = "block";
    document.getElementById("sharedView").style.display = "none";
})
sharedBtn.addEventListener('click', () => {
    document.getElementById("draftsView").style.display = "none";
    document.getElementById("sharedView").style.display = "block";
})