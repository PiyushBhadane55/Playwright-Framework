package data;

public record EventData(
        String title,
        String description,
        String category,
        String city,
        String venue,
        String dateTime,
        String price,
        String totalSeats
) {
}
