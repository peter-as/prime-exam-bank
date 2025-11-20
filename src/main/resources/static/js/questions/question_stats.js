import {Chart, registerables} from 'https://cdn.jsdelivr.net/npm/chart.js/+esm'

Chart.register(...registerables)

const chartElements = document.getElementsByClassName('stats_chart');

for (const chartElement of chartElements) {
    console.log(chartElement.dataset.points);
    const data = JSON.parse(chartElement.dataset.points);
    const labels = Array.from({length: data.length}, (_, i) => i);
    new Chart(chartElement, {
        type: 'bar',
        data: {
            labels: labels,
            datasets: [{
                label: '# of Points',
                data: data,
                borderWidth: 1
            }]
        },
        options: {
            scales: {
                y: {
                    beginAtZero: true
                }
            }
        }
    });
}

