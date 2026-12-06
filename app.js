document.getElementById("searchForm")
.addEventListener("submit", function(event) {

    event.preventDefault();

    let source =
        document.getElementById("source").value;

    let destination =
        document.getElementById("destination").value;

    let url = "api/schedules?source=" +
        encodeURIComponent(source) +
        "&destination=" +
        encodeURIComponent(destination);

    fetch(url)
    .then(response => {
        if (!response.ok) {
            throw new Error("Unable to fetch schedules");
        }
        return response.json();
    })
    .then(data => {

        let rows =
            document.getElementById("scheduleRows");

        rows.innerHTML = "";

        if (data.length === 0) {
            rows.innerHTML =
                "<tr><td colspan='7'>No buses found</td></tr>";
            return;
        }

        data.forEach(bus => {

            let row = `
                <tr>
                    <td>${bus.busNumber}</td>
                    <td>${bus.busName}</td>
                    <td>${bus.source}</td>
                    <td>${bus.destination}</td>
                    <td>${bus.departureTime}</td>
                    <td>${bus.arrivalTime}</td>
                    <td>${bus.travelDate}</td>
                </tr>
            `;

            rows.innerHTML += row;
        });

    })
    .catch(error => {
        document.getElementById("message").innerText =
            "Backend connection failed. Please check the server.";
    });

});