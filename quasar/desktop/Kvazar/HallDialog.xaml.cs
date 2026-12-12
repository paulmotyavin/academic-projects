using FireSharp;
using System.Collections.Generic;
using System.Windows;
using System.Windows.Media;

namespace Kvazar
{
    public partial class HallDialog : Window // Диалоговое окно с отображением подробной информации о зале
    {
        FirebaseClient client;
        public HallDialog(int number)
        {
            InitializeComponent();
            client = new FirebaseClient(App.config);

            Begin(number);
        }
        // Закрытие окна по нажатию на кнопку
        private void Button_Click(object sender, RoutedEventArgs e)
        {
            this.Close();
        }
        // Начальный метод для получения информации о зале
        private async void Begin(int number)
        {
            if (App.IsInternetAvailable())
            {
                var halls = (await client.GetAsync("Halls")).ResultAs<Dictionary<string, Halls>>();
                foreach (var hall in halls)
                {
                    if (hall.Value.number == number)
                    {
                        if (hall.Value.type != "Люкс")
                        {
                            // Смена цвета в зависимости от типа зала
                            CloseBtn.Background = Brushes.Black;
                            BorderB.Background = new SolidColorBrush(Color.FromRgb(15, 20, 167));
                        }

                        titleTbk.Text = "ЗАЛ № " + hall.Value.number.ToString();
                        placesTbk.Text = "Количество мест: " + hall.Value.places.ToString();
                        rowsTbk.Text = "Количество рядов: " + hall.Value.rows.ToString();
                        typeTbk.Text = "Тип зала: " + hall.Value.type;
                        break;
                    }

                }
            }else new ConnectionDialog().ShowDialog();
        }
    }
}
