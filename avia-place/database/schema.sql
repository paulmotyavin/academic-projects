-- Run against an empty database. Based on the 2024 coursework schema.
SET ANSI_NULLS ON;
SET QUOTED_IDENTIFIER ON;
GO

CREATE TABLE [dbo].[Users](
	[id] [int] IDENTITY(1,1) NOT NULL,
	[surname] [varchar](25) NOT NULL,
	[name] [varchar](22) NOT NULL,
	[email] [varchar](35) NOT NULL,
	[password] [varchar](64) NOT NULL,
	[role] [varchar](25) NOT NULL,
	[avatar] [varchar](150) NULL,
PRIMARY KEY CLUSTERED 
(
	[id] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
) ON [PRIMARY]
GO

CREATE TABLE [dbo].[Statuses](
	[id] [int] IDENTITY(1,1) NOT NULL,
	[name] [varchar](30) NOT NULL,
PRIMARY KEY CLUSTERED 
(
	[id] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
) ON [PRIMARY]
GO

CREATE TABLE [dbo].[Reservations](
	[id] [int] IDENTITY(1,1) NOT NULL,
	[id_users] [int] NOT NULL,
	[date] [datetime] NOT NULL,
	[id_statuse] [int] NOT NULL,
PRIMARY KEY CLUSTERED 
(
	[id] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
) ON [PRIMARY]
GO

CREATE TABLE [dbo].[Flights](
	[id] [int] IDENTITY(1,1) NOT NULL,
	[flight_number] [varchar](15) NOT NULL,
	[airport_departure] [int] NOT NULL,
	[airport_arrival] [int] NOT NULL,
	[departure_time] [datetime] NOT NULL,
	[arrival_time] [datetime] NOT NULL,
	[id_aircraft] [int] NOT NULL,
	[id_airlines] [int] NOT NULL,
PRIMARY KEY CLUSTERED 
(
	[id] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
) ON [PRIMARY]
GO

CREATE TABLE [dbo].[SeatsAndClasses](
	[id] [int] IDENTITY(1,1) NOT NULL,
	[rows] [int] NOT NULL,
	[places] [int] NOT NULL,
	[price] [money] NOT NULL,
	[id_class] [int] NOT NULL,
	[id_flight] [int] NOT NULL,
PRIMARY KEY CLUSTERED 
(
	[id] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
) ON [PRIMARY]
GO

CREATE TABLE [dbo].[FlightsAndSeats](
	[id] [int] IDENTITY(1,1) NOT NULL,
	[id_placesAndClasses] [int] NOT NULL,
	[price] [money] NOT NULL,
	[row] [int] NOT NULL,
	[place] [int] NOT NULL,
PRIMARY KEY CLUSTERED 
(
	[id] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
) ON [PRIMARY]
GO

CREATE TABLE [dbo].[Tickets](
	[id] [int] IDENTITY(1,1) NOT NULL,
	[id_reservations] [int] NOT NULL,
	[id_flightsAndSeats] [int] NOT NULL,
PRIMARY KEY CLUSTERED 
(
	[id] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
) ON [PRIMARY]
GO

CREATE TABLE [dbo].[Airlines](
	[id] [int] IDENTITY(1,1) NOT NULL,
	[name] [varchar](50) NOT NULL,
	[country] [varchar](45) NOT NULL,
	[image] [varchar](150) NULL,
PRIMARY KEY CLUSTERED 
(
	[id] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
) ON [PRIMARY]
GO

CREATE TABLE [dbo].[Seats](
	[id] [int] IDENTITY(1,1) NOT NULL,
	[id_aircraft] [int] NOT NULL,
	[number] [int] NOT NULL,
	[class] [varchar](30) NOT NULL,
	[availability] [bit] NOT NULL,
PRIMARY KEY CLUSTERED 
(
	[id] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
) ON [PRIMARY]
GO

CREATE TABLE [dbo].[Airports](
	[id] [int] IDENTITY(1,1) NOT NULL,
	[name] [varchar](65) NOT NULL,
	[city] [varchar](50) NOT NULL,
	[country] [varchar](45) NOT NULL,
	[code] [varchar](5) NOT NULL,
PRIMARY KEY CLUSTERED 
(
	[id] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
) ON [PRIMARY]
GO

CREATE TABLE [dbo].[Aircraft](
	[id] [int] IDENTITY(1,1) NOT NULL,
	[model] [varchar](75) NOT NULL,
	[capacity] [int] NOT NULL,
	[image] [varchar](150) NULL,
PRIMARY KEY CLUSTERED 
(
	[id] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
) ON [PRIMARY]
GO

CREATE TABLE [dbo].[Classes](
	[id] [int] IDENTITY(1,1) NOT NULL,
	[name] [varchar](35) NOT NULL,
PRIMARY KEY CLUSTERED 
(
	[id] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
) ON [PRIMARY]
GO

CREATE TABLE [dbo].[Logging](
	[id] [int] IDENTITY(1,1) NOT NULL,
	[action] [text] NOT NULL,
	[date] [datetime] NOT NULL
) ON [PRIMARY] TEXTIMAGE_ON [PRIMARY]
GO

CREATE TABLE [dbo].[Reviews](
	[id] [int] IDENTITY(1,1) NOT NULL,
	[id_users] [int] NOT NULL,
	[id_airlines] [int] NOT NULL,
	[rating] [int] NOT NULL,
	[text] [varchar](150) NULL,
	[date] [datetime] NOT NULL,
PRIMARY KEY CLUSTERED 
(
	[id] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
) ON [PRIMARY]
GO

CREATE FUNCTION [dbo].[CalculateTicketPrice] 
    (@flightId INT,
     @seatId INT)
RETURNS FLOAT
AS
BEGIN
    DECLARE @ticketPrice FLOAT;
    SELECT @ticketPrice = price 
    FROM FlightsAndSeats 
    WHERE id_flights = @flightId AND id_seats = @seatId;

    RETURN @ticketPrice;
END;
GO

CREATE FUNCTION [dbo].[GetUserReservationsCount] 
    (@userId INT)
RETURNS INT
AS
BEGIN
    DECLARE @reservationCount INT;
    SELECT @reservationCount = COUNT(*) 
    FROM Reservations 
    WHERE id_users = @userId;

    RETURN @reservationCount;
END;
GO

CREATE VIEW [dbo].[UserReservations] AS
SELECT 
    u.id AS user_id,
    u.surname,
    u.name,
    u.email,
    r.id AS reservation_id,
    r.date AS reservation_date,
    s.name AS status_name
FROM 
    Users u
JOIN 
    Reservations r ON u.id = r.id_users
JOIN 
    Statuses s ON r.id_statuse = s.id;
GO

CREATE VIEW [dbo].[AirlineSales] AS SELECT 
        a.name AS AirlineName,
        COUNT(t.id) AS SoldSeats,
        SUM(fas.price) AS TotalSales
    FROM 
        Tickets t
    JOIN 
        FlightsAndSeats fas ON t.id_flightsAndSeats = fas.id
    JOIN 
        SeatsAndClasses sc ON fas.id_placesAndClasses = sc.id
    JOIN 
        Flights f ON sc.id_flight = f.id
    JOIN 
        Airlines a ON f.id_airlines = a.id
    GROUP BY 
        a.name
GO

CREATE VIEW [dbo].[FlightSales] AS 
SELECT 
    f.flight_number AS FlightNumber,
    COUNT(t.id) AS TotalTicketsSold,
    SUM(fas.price) AS TotalSales
FROM 
    Flights f
LEFT JOIN 
    SeatsAndClasses sc ON f.id = sc.id_flight
LEFT JOIN 
    FlightsAndSeats fas ON sc.id = fas.id_placesAndClasses
LEFT JOIN 
    Tickets t ON fas.id = t.id_flightsAndSeats
GROUP BY 
    f.id, f.flight_number
GO

CREATE VIEW [dbo].[AvailableSeats] AS
SELECT 
    fs.id AS flight_seat_id,
    f.flight_number,
    s.number AS seat_number,
    s.class,
    fs.price
FROM 
    FlightsAndSeats fs
JOIN 
    Flights f ON fs.id_flights = f.id
JOIN 
    Seats s ON fs.id_seats = s.id
WHERE 
    s.availability = 1;
GO

CREATE VIEW [dbo].[AirportFlightCount] AS
SELECT 
    a.id AS airport_id,
    a.name AS airport_name,
    a.city,
    a.country,
    COUNT(f.id) AS flight_count
FROM 
    Airports a
LEFT JOIN 
    Flights f ON a.id = f.airport_departure OR a.id = f.airport_arrival
GROUP BY 
    a.id, a.name, a.city, a.country;
GO

ALTER TABLE [dbo].[Flights]  WITH CHECK ADD  CONSTRAINT [FK_Flights_Aircraft] FOREIGN KEY([id_aircraft])
REFERENCES [dbo].[Aircraft] ([id])
GO

ALTER TABLE [dbo].[Flights] CHECK CONSTRAINT [FK_Flights_Aircraft]
GO

ALTER TABLE [dbo].[Flights]  WITH CHECK ADD  CONSTRAINT [FK_Flights_Airlines] FOREIGN KEY([id_airlines])
REFERENCES [dbo].[Airlines] ([id])
GO

ALTER TABLE [dbo].[Flights] CHECK CONSTRAINT [FK_Flights_Airlines]
GO

ALTER TABLE [dbo].[Flights]  WITH CHECK ADD  CONSTRAINT [FK_Flights_Airport_Arrival] FOREIGN KEY([airport_arrival])
REFERENCES [dbo].[Airports] ([id])
GO

ALTER TABLE [dbo].[Flights] CHECK CONSTRAINT [FK_Flights_Airport_Arrival]
GO

ALTER TABLE [dbo].[Flights]  WITH CHECK ADD  CONSTRAINT [FK_Flights_Airport_Departure] FOREIGN KEY([airport_departure])
REFERENCES [dbo].[Airports] ([id])
GO

ALTER TABLE [dbo].[Flights] CHECK CONSTRAINT [FK_Flights_Airport_Departure]
GO

ALTER TABLE [dbo].[FlightsAndSeats]  WITH CHECK ADD FOREIGN KEY([id_placesAndClasses])
REFERENCES [dbo].[SeatsAndClasses] ([id])
GO

ALTER TABLE [dbo].[Reservations]  WITH CHECK ADD  CONSTRAINT [FK_Reservations_Statuses] FOREIGN KEY([id_statuse])
REFERENCES [dbo].[Statuses] ([id])
GO

ALTER TABLE [dbo].[Reservations] CHECK CONSTRAINT [FK_Reservations_Statuses]
GO

ALTER TABLE [dbo].[Reservations]  WITH CHECK ADD  CONSTRAINT [FK_Reservations_Users] FOREIGN KEY([id_users])
REFERENCES [dbo].[Users] ([id])
GO

ALTER TABLE [dbo].[Reservations] CHECK CONSTRAINT [FK_Reservations_Users]
GO

ALTER TABLE [dbo].[Reviews]  WITH CHECK ADD  CONSTRAINT [FK_Reviews_Airlines] FOREIGN KEY([id_airlines])
REFERENCES [dbo].[Airlines] ([id])
GO

ALTER TABLE [dbo].[Reviews] CHECK CONSTRAINT [FK_Reviews_Airlines]
GO

ALTER TABLE [dbo].[Reviews]  WITH CHECK ADD  CONSTRAINT [FK_Reviews_Users] FOREIGN KEY([id_users])
REFERENCES [dbo].[Users] ([id])
GO

ALTER TABLE [dbo].[Reviews] CHECK CONSTRAINT [FK_Reviews_Users]
GO

ALTER TABLE [dbo].[Seats]  WITH CHECK ADD  CONSTRAINT [FK_Seats_Aircraft] FOREIGN KEY([id_aircraft])
REFERENCES [dbo].[Aircraft] ([id])
GO

ALTER TABLE [dbo].[Seats] CHECK CONSTRAINT [FK_Seats_Aircraft]
GO

ALTER TABLE [dbo].[SeatsAndClasses]  WITH CHECK ADD FOREIGN KEY([id_class])
REFERENCES [dbo].[Classes] ([id])
GO

ALTER TABLE [dbo].[SeatsAndClasses]  WITH CHECK ADD FOREIGN KEY([id_flight])
REFERENCES [dbo].[Flights] ([id])
GO

ALTER TABLE [dbo].[Tickets]  WITH CHECK ADD FOREIGN KEY([id_flightsAndSeats])
REFERENCES [dbo].[FlightsAndSeats] ([id])
GO

ALTER TABLE [dbo].[Tickets]  WITH CHECK ADD FOREIGN KEY([id_reservations])
REFERENCES [dbo].[Reservations] ([id])
GO

CREATE PROCEDURE [dbo].[AddReservation] 
    @userId INT,
    @reservationDate DATETIME,
    @statusId INT
AS
BEGIN
    INSERT INTO Reservations (id_users, date, id_statuse) 
    VALUES (@userId, @reservationDate, @statusId);
END;
GO

CREATE PROCEDURE [dbo].[UpdateReservationStatusIfFlightArrived]
    @UserId INT
AS
BEGIN
    SET NOCOUNT ON;

    -- Обновляем статус резервации на "завершено" (id = 3) для всех билетов пользователя,
    -- если время прибытия рейса прошло
    UPDATE Reservations
    SET id_statuse = 3
    WHERE id IN (
        SELECT r.id
        FROM Reservations r
        JOIN Tickets t ON r.id = t.id_reservations
        JOIN FlightsAndSeats fs ON t.id_flightsAndSeats = fs.id
        JOIN SeatsAndClasses sc ON fs.id_placesAndClasses = sc.id
        JOIN Flights f ON sc.id_flight = f.id
        WHERE r.id_users = @UserId
        AND f.arrival_time < GETDATE()  -- текущее время
    );
END;
GO

CREATE PROCEDURE [dbo].[UpdateSeatAvailability] 
    @seatId INT,
    @newAvailability BIT
AS
BEGIN
    UPDATE Seats 
    SET availability = @newAvailability 
    WHERE id = @seatId;
END;
GO
