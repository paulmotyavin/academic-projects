using System;
using System.Linq;
using System.Windows;
using System.Windows.Controls;
using System.Windows.Input;

namespace Kvazar
{
    public partial class AdminWindow : Window // Окно админа с навигацией по страницам
    {
        private int action = 0;
        private ListBoxItem previous = null;

        public AdminWindow()
        {
            InitializeComponent();
            var filmsItem = NavigationList.Items.Cast<ListBoxItem>().FirstOrDefault(item => item.Name == "FilmsItem");
            filmsItem.IsSelected = true;
        }
        // Событие перетаскивания окна зажатием ЛКМ
        private void DragGrid_MouseDown(object sender, MouseButtonEventArgs e)
        {
            if (e.ChangedButton == MouseButton.Left)
            {
                this.DragMove();
            }
        }
        // События сворачивания окна
        private void HideBtn_MouseDown(object sender, MouseButtonEventArgs e)
        {
            this.WindowState = WindowState.Minimized;
        }
        // Событие закрытия окна
        private void Image_MouseDown(object sender, MouseButtonEventArgs e)
        {
            this.Close();
        }
        // Событие открытия окна в полноэкранном/обычном режиме со сменой иконок
        private void SvgViewbox_MouseDown(object sender, MouseButtonEventArgs e)
        {
            string imageSource = (action % 2 == 0) ? "fullscreen1.svg" : "fullscreen.svg";
            FullScreenImg.Source = new Uri($@"\imgs\{imageSource}", UriKind.Relative);

            WindowState = (action % 2 == 0) ? WindowState.Maximized : WindowState.Normal;

            action++;
        }
        // Событие выбора страницы
        private void OnSelected(object sender, RoutedEventArgs e)
        {
            ListBoxItem lbi = e.Source as ListBoxItem;
            if (lbi != null)
            {
                if (previous != null && (previous.Name == "ProfileItem" || lbi.Name == "ProfileItem"))
                {
                    previous.IsSelected = false;
                }
                // Выбор открытия страницы в зависимости от нажатого элемента
                switch (lbi.Name)
                {
                    case "FilmsItem":
                        PageFrame.Content = new FilmsPage();
                        break;
                    case "SessionsItem":
                        PageFrame.Content = new SessionsPage();
                        break;
                    case "HallsItem":
                        PageFrame.Content = new HallsPage();
                        break;
                    case "EmployeesItem":
                        PageFrame.Content = new EmployeesPage();
                        break;
                    default:
                        PageFrame.Content = new ProfilePage(this);
                        break;
                }
                previous = lbi;
            }
        }
    }
}