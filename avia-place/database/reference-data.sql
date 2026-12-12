-- Selected source rows with image paths removed.
SET IDENTITY_INSERT [dbo].[Aircraft] ON
GO

INSERT [dbo].[Aircraft] ([id], [model], [capacity], [image]) VALUES (1, N'Airbus A320', 150, NULL)
GO

INSERT [dbo].[Aircraft] ([id], [model], [capacity], [image]) VALUES (2, N'Boeing 737', 230, NULL)
GO

INSERT [dbo].[Aircraft] ([id], [model], [capacity], [image]) VALUES (3, N'Embraer E190', 114, NULL)
GO

SET IDENTITY_INSERT [dbo].[Aircraft] OFF
GO

SET IDENTITY_INSERT [dbo].[Airlines] ON
GO

INSERT [dbo].[Airlines] ([id], [name], [country], [image]) VALUES (1, N'Аэрофлот', N'Россия', NULL)
GO

INSERT [dbo].[Airlines] ([id], [name], [country], [image]) VALUES (2, N'S7 Airlines', N'Россия', NULL)
GO

SET IDENTITY_INSERT [dbo].[Airlines] OFF
GO

SET IDENTITY_INSERT [dbo].[Airports] ON
GO

INSERT [dbo].[Airports] ([id], [name], [city], [country], [code]) VALUES (2, N'Внуково', N'Москва', N'Россия', N'VKO')
GO

INSERT [dbo].[Airports] ([id], [name], [city], [country], [code]) VALUES (3, N'Шереметьево', N'Москва', N'Россия', N'SVO')
GO

INSERT [dbo].[Airports] ([id], [name], [city], [country], [code]) VALUES (4, N'Домодедово', N'Москва', N'Россия', N'DME')
GO

INSERT [dbo].[Airports] ([id], [name], [city], [country], [code]) VALUES (5, N'Пулково', N'Санкт-Петербург', N'Россия', N'LED')
GO

INSERT [dbo].[Airports] ([id], [name], [city], [country], [code]) VALUES (6, N'Международный аэропорт Лос-Анджелеса', N'Лос-Анджелес', N'США', N'LAX')
GO

INSERT [dbo].[Airports] ([id], [name], [city], [country], [code]) VALUES (7, N'Международный аэропорт имени Джона Кеннеди', N'Нью-Йорк', N'США', N'JFK')
GO

INSERT [dbo].[Airports] ([id], [name], [city], [country], [code]) VALUES (8, N'Аэропорт Хитроу', N'Лондон', N'Великобритания', N'LHR')
GO

INSERT [dbo].[Airports] ([id], [name], [city], [country], [code]) VALUES (9, N'Аэропорт Шарль де Голль', N'Париж', N'Франция', N'CDG')
GO

INSERT [dbo].[Airports] ([id], [name], [city], [country], [code]) VALUES (10, N'Международный аэропорт Токио', N'Токио', N'Япония', N'HND')
GO

INSERT [dbo].[Airports] ([id], [name], [city], [country], [code]) VALUES (11, N'Аэропорт Франкфурта', N'Франкфурт', N'Германия', N'FRA')
GO

INSERT [dbo].[Airports] ([id], [name], [city], [country], [code]) VALUES (12, N'Международный аэропорт Дубая', N'Дубай', N'Объединенные Арабские Эмираты', N'DXB')
GO

INSERT [dbo].[Airports] ([id], [name], [city], [country], [code]) VALUES (13, N'Международный аэропорт Пекин', N'Пекин', N'Китай', N'PEK')
GO

INSERT [dbo].[Airports] ([id], [name], [city], [country], [code]) VALUES (14, N'Международный аэропорт Гонконга', N'Гонконг', N'Гонконг', N'HKG')
GO

INSERT [dbo].[Airports] ([id], [name], [city], [country], [code]) VALUES (16, N'Международный аэропорт Торонто Пирсон', N'Торонто', N'Канада', N'YYZ')
GO

INSERT [dbo].[Airports] ([id], [name], [city], [country], [code]) VALUES (17, N'Аэропорт Схипхол', N'Амстердам', N'Нидерланды', N'AMS')
GO

INSERT [dbo].[Airports] ([id], [name], [city], [country], [code]) VALUES (18, N'Аэропорт Ататюрка', N'Стамбул', N'Турция', N'IST')
GO

INSERT [dbo].[Airports] ([id], [name], [city], [country], [code]) VALUES (19, N'Аэропорт Бархас', N'Мадрид', N'Испания', N'MAD')
GO

INSERT [dbo].[Airports] ([id], [name], [city], [country], [code]) VALUES (20, N'Международный аэропорт Мехико', N'Мехико', N'Мексика', N'MEX')
GO

SET IDENTITY_INSERT [dbo].[Airports] OFF
GO

SET IDENTITY_INSERT [dbo].[Classes] ON
GO

INSERT [dbo].[Classes] ([id], [name]) VALUES (1, N'Эконом')
GO

INSERT [dbo].[Classes] ([id], [name]) VALUES (2, N'Бизнес')
GO

INSERT [dbo].[Classes] ([id], [name]) VALUES (3, N'Первый класс')
GO

SET IDENTITY_INSERT [dbo].[Classes] OFF
GO

SET IDENTITY_INSERT [dbo].[Statuses] ON
GO

INSERT [dbo].[Statuses] ([id], [name]) VALUES (1, N'Оплачено')
GO

INSERT [dbo].[Statuses] ([id], [name]) VALUES (2, N'Отменено')
GO

INSERT [dbo].[Statuses] ([id], [name]) VALUES (3, N'Завершено')
GO

SET IDENTITY_INSERT [dbo].[Statuses] OFF
GO

SET IDENTITY_INSERT [dbo].[Flights] ON
GO

INSERT [dbo].[Flights] ([id], [flight_number], [airport_departure], [airport_arrival], [departure_time], [arrival_time], [id_aircraft], [id_airlines]) VALUES (2, N'RU1432', 2, 6, CAST(N'2024-11-04T17:30:00.000' AS DateTime), CAST(N'2024-11-05T09:05:00.000' AS DateTime), 2, 1)
GO

INSERT [dbo].[Flights] ([id], [flight_number], [airport_departure], [airport_arrival], [departure_time], [arrival_time], [id_aircraft], [id_airlines]) VALUES (4, N'QW1674', 5, 9, CAST(N'2024-11-05T15:00:00.000' AS DateTime), CAST(N'2024-11-06T00:00:00.000' AS DateTime), 1, 2)
GO

INSERT [dbo].[Flights] ([id], [flight_number], [airport_departure], [airport_arrival], [departure_time], [arrival_time], [id_aircraft], [id_airlines]) VALUES (5, N'CD9535', 3, 9, CAST(N'2024-11-16T00:00:00.000' AS DateTime), CAST(N'2024-11-16T13:15:00.000' AS DateTime), 3, 1)
GO

INSERT [dbo].[Flights] ([id], [flight_number], [airport_departure], [airport_arrival], [departure_time], [arrival_time], [id_aircraft], [id_airlines]) VALUES (6, N'JF8429', 5, 12, CAST(N'2024-11-17T12:05:00.000' AS DateTime), CAST(N'2024-11-17T18:10:00.000' AS DateTime), 2, 2)
GO

INSERT [dbo].[Flights] ([id], [flight_number], [airport_departure], [airport_arrival], [departure_time], [arrival_time], [id_aircraft], [id_airlines]) VALUES (7, N'CD9535', 4, 8, CAST(N'2024-11-17T01:00:00.000' AS DateTime), CAST(N'2024-11-17T06:00:00.000' AS DateTime), 1, 1)
GO

INSERT [dbo].[Flights] ([id], [flight_number], [airport_departure], [airport_arrival], [departure_time], [arrival_time], [id_aircraft], [id_airlines]) VALUES (8, N'SW2324', 2, 6, CAST(N'2024-11-19T12:00:00.000' AS DateTime), CAST(N'2024-11-20T00:00:00.000' AS DateTime), 1, 1)
GO

INSERT [dbo].[Flights] ([id], [flight_number], [airport_departure], [airport_arrival], [departure_time], [arrival_time], [id_aircraft], [id_airlines]) VALUES (9, N'SW2324', 2, 6, CAST(N'2024-11-27T18:00:00.000' AS DateTime), CAST(N'2024-11-28T00:00:00.000' AS DateTime), 1, 1)
GO

SET IDENTITY_INSERT [dbo].[Flights] OFF
GO

SET IDENTITY_INSERT [dbo].[SeatsAndClasses] ON
GO

INSERT [dbo].[SeatsAndClasses] ([id], [rows], [places], [price], [id_class], [id_flight]) VALUES (28, 5, 5, 10500.0000, 2, 2)
GO

INSERT [dbo].[SeatsAndClasses] ([id], [rows], [places], [price], [id_class], [id_flight]) VALUES (29, 2, 5, 50000.0000, 3, 4)
GO

INSERT [dbo].[SeatsAndClasses] ([id], [rows], [places], [price], [id_class], [id_flight]) VALUES (30, 15, 6, 15478.0000, 1, 5)
GO

INSERT [dbo].[SeatsAndClasses] ([id], [rows], [places], [price], [id_class], [id_flight]) VALUES (31, 5, 3, 25590.0000, 2, 5)
GO

INSERT [dbo].[SeatsAndClasses] ([id], [rows], [places], [price], [id_class], [id_flight]) VALUES (32, 3, 3, 41490.0000, 3, 5)
GO

INSERT [dbo].[SeatsAndClasses] ([id], [rows], [places], [price], [id_class], [id_flight]) VALUES (33, 25, 7, 19110.0000, 1, 6)
GO

INSERT [dbo].[SeatsAndClasses] ([id], [rows], [places], [price], [id_class], [id_flight]) VALUES (34, 8, 5, 33430.0000, 2, 6)
GO

INSERT [dbo].[SeatsAndClasses] ([id], [rows], [places], [price], [id_class], [id_flight]) VALUES (35, 5, 3, 56790.0000, 3, 6)
GO

INSERT [dbo].[SeatsAndClasses] ([id], [rows], [places], [price], [id_class], [id_flight]) VALUES (36, 25, 5, 45000.0000, 1, 8)
GO

INSERT [dbo].[SeatsAndClasses] ([id], [rows], [places], [price], [id_class], [id_flight]) VALUES (37, 5, 3, 57000.0000, 2, 8)
GO

INSERT [dbo].[SeatsAndClasses] ([id], [rows], [places], [price], [id_class], [id_flight]) VALUES (38, 5, 2, 61590.0000, 3, 8)
GO

SET IDENTITY_INSERT [dbo].[SeatsAndClasses] OFF
GO

SET IDENTITY_INSERT [dbo].[FlightsAndSeats] ON
GO

INSERT [dbo].[FlightsAndSeats] ([id], [id_placesAndClasses], [price], [row], [place]) VALUES (20, 33, 38220.0000, 1, 1)
GO

INSERT [dbo].[FlightsAndSeats] ([id], [id_placesAndClasses], [price], [row], [place]) VALUES (21, 33, 38220.0000, 1, 2)
GO

INSERT [dbo].[FlightsAndSeats] ([id], [id_placesAndClasses], [price], [row], [place]) VALUES (22, 35, 56790.0000, 4, 1)
GO

INSERT [dbo].[FlightsAndSeats] ([id], [id_placesAndClasses], [price], [row], [place]) VALUES (23, 33, 19110.0000, 3, 3)
GO

INSERT [dbo].[FlightsAndSeats] ([id], [id_placesAndClasses], [price], [row], [place]) VALUES (24, 33, 19110.0000, 1, 3)
GO

INSERT [dbo].[FlightsAndSeats] ([id], [id_placesAndClasses], [price], [row], [place]) VALUES (25, 36, 135000.0000, 24, 2)
GO

INSERT [dbo].[FlightsAndSeats] ([id], [id_placesAndClasses], [price], [row], [place]) VALUES (26, 36, 135000.0000, 23, 3)
GO

INSERT [dbo].[FlightsAndSeats] ([id], [id_placesAndClasses], [price], [row], [place]) VALUES (27, 36, 135000.0000, 22, 3)
GO

SET IDENTITY_INSERT [dbo].[FlightsAndSeats] OFF
GO

-- Move the original schedule to future dates for the flight search.
DECLARE @offsetDays int = (
    SELECT DATEDIFF(day, MIN(departure_time), DATEADD(day, 1, GETDATE()))
    FROM dbo.Flights
);
UPDATE dbo.Flights
SET departure_time = DATEADD(day, @offsetDays, departure_time),
    arrival_time = DATEADD(day, @offsetDays, arrival_time);
GO
