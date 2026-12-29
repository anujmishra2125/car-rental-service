MERGE INTO vehicle (registration_number, vehicle_type)
    KEY (registration_number)
    VALUES
    ('SED-101', 'SEDAN'),
    ('SED-102', 'SEDAN'),
    ('SUV-101', 'SUV'),
    ('SUV-102', 'SUV'),
    ('VAN-101', 'VAN'),
    ('VAN-102', 'VAN'),
    ('TRK-101', 'PICKUP_TRUCK'),
    ('TRK-102', 'PICKUP_TRUCK');