const questions = [
  { question: 'O que é o Conecte-SE 50+?', answer: 'É uma comunidade para pessoas com 50 anos ou mais em Sergipe. Você pode conhecer pessoas, compartilhar experiências e encontrar apoio para seus projetos.' },
  { question: 'Como encontro profissionais?', answer: 'Acesse Pessoas para explorar perfis ou use a Busca Inteligente para descrever o que procura. Abra um perfil para conhecer a trajetória e solicitar uma conexão.' },
  { question: 'Como faço uma conexão?', answer: 'Clientes podem abrir o perfil de um profissional e enviar uma solicitação. Quando a outra pessoa aceitar, a conexão aparecerá na sua lista.' },
  { question: 'Quando posso enviar mensagens?', answer: 'A conversa fica disponível depois que uma solicitação de conexão é aceita. Acesse Mensagens ou use o botão Conversar na lista de conexões.' },
  { question: 'Como atualizo meu perfil?', answer: 'Acesse Meu perfil para editar suas informações, interesses e, se você for profissional, suas experiências.' },
  { question: 'Quem pode ver meus dados?', answer: 'As informações que você adiciona ao perfil ajudam outras pessoas da comunidade a conhecer sua trajetória. Evite incluir dados sensíveis na apresentação pública.' },
]
export default function Faq() {
  return <div className="faq-page">
    <div className="page-heading"><span className="eyebrow">CENTRAL DE AJUDA</span><h1>Perguntas frequentes</h1><p>Respostas para as principais dúvidas sobre o Conecte-SE 50+.</p></div>
    <div className="faq-list">{questions.map(({ question, answer }) => <details className="faq-item" key={question}><summary>{question}</summary><p>{answer}</p></details>)}</div>
  </div>
}