INSERT INTO properties(id, user_id, name, build_year, city, district, ping, down_payment)
VALUES
    (1, 1, '板橋溫馨三房', 2018, '新北市', '板橋區', 30.50, 2400000),
    (2, 1, '竹北電梯華廈', 2014, '新竹縣', '竹北市', 26, 3000000),
    (3, 1, '台南老家透天', 1996, '台南市', '東區', 35, 8500000)
  ;

INSERT INTO mortgages(id, property_id, loan_amount, annual_rate, years, start_date, backfilled_periods)
VALUES
    (1, 1, 9600000, 2.2, 30, '2021-06-15', 65),
    (2, 2, 7000000, 1.9, 20, '2018-04-15', 103)
  ;

INSERT INTO accounts (id, user_id, name, balance)
VALUES
    (1, 1, '國泰世華銀行', 3000000),
    (2, 1, '台北富邦銀行', 30000)
  ;