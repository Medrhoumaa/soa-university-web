using System.Text.Json.Serialization;

var builder = WebApplication.CreateBuilder(args);

builder.Services.ConfigureHttpJsonOptions(opt =>
{
    opt.SerializerOptions.DefaultIgnoreCondition = JsonIgnoreCondition.WhenWritingNull;
});

var app = builder.Build();

app.MapGet("/health", () => Results.Ok(new { status = "ok", service = "billing-service" }));

record InvoiceItem(string Label, decimal Amount);
record Invoice(int StudentId, string Currency, decimal Total, List<InvoiceItem> Items, DateTime IssuedAt);

app.MapGet("/invoice/{studentId:int}", (int studentId) =>
{
    var items = new List<InvoiceItem>
    {
        new("Registration fee", 120.00m),
        new("Library fee", 35.00m),
        new("Exam fee", 50.00m)
    };

    var total = items.Sum(i => i.Amount);

    var invoice = new Invoice(
        StudentId: studentId,
        Currency: "TND",
        Total: total,
        Items: items,
        IssuedAt: DateTime.UtcNow
    );

    return Results.Ok(invoice);
});

app.Run();
