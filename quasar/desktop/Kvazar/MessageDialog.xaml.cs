using System.Windows;

namespace Kvazar
{
    public partial class MessageDialog : Window // Диалоговое окно с сообщением
    {
        public MessageDialog(string Message)
        {
            InitializeComponent();
            MessageTb.Text = Message; // Сообщение, которое будет отображаться
        }
        // Метод для закрытия диалогового окна
        private void CloseBtn_Click(object sender, RoutedEventArgs e)
        {
            this.Close();
        }
        // Метод для отображения диалогового окна с сообщением
        public void Show(string Message)
        {
            MessageTb.Text = Message;
            MessageDialog message = new MessageDialog(Message);
            message.ShowDialog();
        }
    }
}
