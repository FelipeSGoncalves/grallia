import { Descriptions } from "antd";

import { educationLevels, TeacherApplication } from "@/services/teacherRequestService";

/** O que a pessoa informou no pedido. Usado no perfil dela e na página da administração. */
export default function TeacherApplicationDetails({ application }: { application: TeacherApplication }) {
  const { educationLevel, educationCourse, institution, area, experience, profileUrl, courseTitle, courseSummary } = application;
  const level = educationLevels[educationLevel];
  const text = { whiteSpace: "pre-line", overflowWrap: "anywhere" } as const;

  return (
    <Descriptions
      size="small"
      layout="vertical"
      column={{ xs: 1, md: 2, lg: 2, xl: 2, xxl: 2 }}
      items={[
        {
          key: "formacao",
          label: "Formação",
          children: <span style={text}>{educationCourse === level ? level : `${level} em ${educationCourse}`}, {institution}</span>,
        },
        { key: "area", label: "Área em que quer ensinar", children: area },
        { key: "experiencia", label: "Experiência", span: "filled", children: <span style={text}>{experience}</span> },
        {
          key: "curso",
          label: "Primeiro curso",
          span: "filled",
          children: <span style={text}><strong>{courseTitle}</strong><br />{courseSummary}</span>,
        },
        {
          key: "link",
          label: "Lattes, LinkedIn ou site",
          span: "filled",
          children: profileUrl
            ? <a href={profileUrl} target="_blank" rel="noopener noreferrer nofollow" style={text}>{profileUrl}</a>
            : "Não informado",
        },
      ]}
    />
  );
}
